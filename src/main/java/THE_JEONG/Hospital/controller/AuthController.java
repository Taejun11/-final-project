package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.dto.UserDto;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.repository.UserRepository;
import THE_JEONG.Hospital.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/login")
    public String loginPage() {
        return "login"; // templates/login.html
    }

    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("userDto", new UserDto());
        return "signup"; // templates/signup.html
    }

    @PostMapping("/signup")
    public String signup(@ModelAttribute UserDto userDto) {
        // UserService 호출해서 저장
        userService.register(userDto);
        return "redirect:/login";
    }

    @GetMapping("/social-signup")
    public String socialSignupForm(HttpSession session, Model model) {
        User oauthUser = (User) session.getAttribute("oauthUser"); // User로 캐스팅
        if (oauthUser == null) return "redirect:/login"; // oauthUser가 없다면 로그인 페이지로 리디렉션

        // UserDto에 세션 정보 추가
        UserDto dto = new UserDto();
        dto.setEmail(oauthUser.getEmail());
        dto.setName(oauthUser.getName());
        dto.setSocialId(oauthUser.getSocialId()); // socialId 추가
        dto.setProviderId(oauthUser.getProviderId()); // providerId 추가

        model.addAttribute("userDto", dto); // userDto를 모델에 추가하여 Thymeleaf에서 사용
        return "social-signup"; // social-signup.html 페이지로 리디렉션
    }

    @PostMapping("/social-signup")
    public String completeSocialSignup(@ModelAttribute UserDto dto, HttpSession session) {
        // 세션에서 oauthUser 객체 가져오기
        User oauthUser = (User) session.getAttribute("oauthUser");
        if (oauthUser == null) return "redirect:/login";

        // 이메일을 기준으로 기존 사용자가 존재하는지 확인
        User user = userRepository.findByEmail(dto.getEmail());

        if (user == null) {
            user = new User();
            user.setEmail(dto.getEmail());
            user.setName(dto.getName());
            user.setPhone(dto.getPhone());
            user.setAddress(dto.getAddress());
            user.setPassword("SOCIAL_LOGIN");
            user.setRole("U");
            user.setSocialId(dto.getSocialId());
            user.setProviderId(dto.getProviderId());
            user.setCreatedAt(LocalDateTime.now());

            user.setGender(dto.getGender()); // 성별
            user.setBirthDate(dto.getBirthDate()); // 생년월일
            user.setProvider(oauthUser.getProvider());

            userRepository.save(user);
        } else {
            user.setPhone(dto.getPhone());
            user.setAddress(dto.getAddress());
            user.setGender(dto.getGender());
            user.setBirthDate(dto.getBirthDate());

            userRepository.save(user);
        }

        session.removeAttribute("oauthUser");
        return "redirect:/login";
    }

    @GetMapping("/loginSuccess")
    public String loginSuccess(@AuthenticationPrincipal OAuth2User oAuth2User, HttpSession session) {
        String email = oAuth2User.getAttribute("email");
        if (email == null || email.isBlank()) return "redirect:/login";

        // 이메일로 유저 찾기
        User user = userRepository.findByEmail(email);

        if (user == null) {
            // 신규 유저라면 세션에 추가 (DB 저장 전)
            user = new User();
            user.setEmail(email);
            user.setName(oAuth2User.getAttribute("name"));
            user.setRole("U"); // 기본 역할은 'U' (손님)
            session.setAttribute("oauthUser", user); // 세션에 저장
            return "redirect:/social-signup"; // 추가 정보 입력 페이지로 리디렉션
        }

        // 유저 정보가 DB에 존재하면, 추가 정보가 없다면 리디렉션
        String phone = user.getPhone();
        String address = user.getAddress();
        if (phone == null || phone.isBlank() || address == null || address.isBlank()) {
            session.setAttribute("oauthUser", user);
            return "redirect:/social-signup"; // 전화번호 및 주소 입력 페이지로 리디렉션
        }

        return "redirect:/"; // 이미 모든 정보가 있으면 대시보드나 마이페이지로 이동
    }

}
