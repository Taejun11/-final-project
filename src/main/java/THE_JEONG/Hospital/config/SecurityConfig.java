package THE_JEONG.Hospital.config;

import THE_JEONG.Hospital.service.PrincipalOauth2UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestRedirectFilter;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.web.SecurityFilterChain;

import java.util.HashMap;
import java.util.Map;
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private PrincipalOauth2UserService principalOauth2UserService;

    @Bean
    public SecurityFilterChain config(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // 일반 로그인 사용자
                        .requestMatchers(
                                "/", "/index", "/css/**", "/js/**", "/images/**",
                                "/user/**", "/pay/**", "/userEdit", "/myPage",
                                "/qnas/create", "/qnas/edit", "/qnas/new"
                        ).permitAll()

                        // 의사 전용
                        .requestMatchers("/doctors/edit/**", "/doctors/schedule/**", "/doctors/profile/update")
                        .hasRole("D")

                        // 관리자 전용
                        .requestMatchers("/admin/**").hasRole("A")

                        // 나머지는 인증 필요
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(principalOauth2UserService)
                        )
                        .defaultSuccessUrl("/loginSuccess", true)
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/")
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 선택사항: provider별 인증 요청 커스터마이즈가 필요할 경우 사용
    private OAuth2AuthorizationRequestResolver customAuthorizationRequestResolver(ClientRegistrationRepository repo) {
        DefaultOAuth2AuthorizationRequestResolver defaultResolver =
                new DefaultOAuth2AuthorizationRequestResolver(repo, OAuth2AuthorizationRequestRedirectFilter.DEFAULT_AUTHORIZATION_REQUEST_BASE_URI);

        return new OAuth2AuthorizationRequestResolver() {
            @Override
            public OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
                OAuth2AuthorizationRequest originalRequest = defaultResolver.resolve(request);
                return customizeRequestByProvider(request, originalRequest);
            }

            @Override
            public OAuth2AuthorizationRequest resolve(HttpServletRequest request, String clientRegistrationId) {
                OAuth2AuthorizationRequest originalRequest = defaultResolver.resolve(request, clientRegistrationId);
                return customizeRequestByProvider(request, originalRequest);
            }

            private OAuth2AuthorizationRequest customizeRequestByProvider(HttpServletRequest request, OAuth2AuthorizationRequest originalRequest) {
                if (originalRequest != null) {
                    String requestUri = request.getRequestURI();
                    String registrationId = requestUri.substring(requestUri.lastIndexOf("/") + 1);

                    Map<String, Object> extraParams = new HashMap<>(originalRequest.getAdditionalParameters());

                    if ("kakao".equals(registrationId)) {
                        extraParams.put("prompt", "login");
                    } else if ("google".equals(registrationId)) {
                        extraParams.put("prompt", "select_account");
                    }

                    return OAuth2AuthorizationRequest.from(originalRequest)
                            .additionalParameters(extraParams)
                            .build();
                }
                return originalRequest;
            }
        };
    }
}
