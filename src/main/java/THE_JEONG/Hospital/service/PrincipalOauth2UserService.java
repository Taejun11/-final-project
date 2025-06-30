package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.oauth.GoogleUserInfo;
import THE_JEONG.Hospital.oauth.KakaoUserInfo;
import THE_JEONG.Hospital.oauth.OAuth2UserInfo;
import THE_JEONG.Hospital.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PrincipalOauth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Autowired
    private HttpServletRequest request; // 세션 접근용

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        OAuth2UserInfo oAuth2UserInfo;

        String provider = userRequest.getClientRegistration().getRegistrationId();

        if ("google".equals(provider)) {
            oAuth2UserInfo = new GoogleUserInfo(oAuth2User.getAttributes());
        } else if ("kakao".equals(provider)) {
            oAuth2UserInfo = new KakaoUserInfo(oAuth2User.getAttributes());
        } else {
            throw new OAuth2AuthenticationException(new OAuth2Error("unsupported_provider"));
        }

        String providerId = oAuth2UserInfo.getProviderId();
        String email = oAuth2UserInfo.getEmail();
        if (email == null || email.isEmpty()) {
            email = provider + "_" + providerId + "@noemail.com";
        }
        String socialId = provider + "_" + providerId;

        Optional<User> optionalUser = userRepository.findByEmail(email);
        User user;

        if (optionalUser.isEmpty()) {
            user = new User();
            user.setEmail(email);
            user.setName(oAuth2UserInfo.getName());
            user.setProvider(provider);
            user.setProviderId(providerId);
            user.setSocialId(socialId);
            user.setRole("U");

            // 세션에 저장, DB 저장은 하지 않음
            request.getSession().setAttribute("oauthUser", user);
        } else {
            user = optionalUser.get();
            user.setProviderId(providerId);
            user.setSocialId(socialId);
            userRepository.save(user);
        }

        Map<String, Object> attributes = new HashMap<>(oAuth2User.getAttributes());
        attributes.put("email", email); // 확실하게 들어가도록
        attributes.put("socialId", socialId); // 사용자 정의 ID

        return new DefaultOAuth2User(
                Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")),
                attributes,
                "email" // 여기서 email은 반드시 들어가도록 해야 함
        );
    }
}
