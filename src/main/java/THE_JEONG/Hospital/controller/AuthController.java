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
        Map<String, String> oauthUser = (Map<String, String>) session.getAttribute("oauthUser");
        if (oauthUser == null) return "redirect:/login";

        UserDto dto = new UserDto();
        dto.setEmail(oauthUser.get("email"));
        dto.setName(oauthUser.get("name"));
        model.addAttribute("userDto", dto);
        return "social-signup";
    }

    @PostMapping("/social-signup")
    public String completeSocialSignup(@ModelAttribute UserDto dto, HttpSession session) {
        Map<String, String> oauthUser = (Map<String, String>) session.getAttribute("oauthUser");
        if (oauthUser == null) return "redirect:/login";

        Optional<User> optionalUser = userRepository.findByEmail(dto.getEmail());
        User user;

        if (optionalUser.isPresent()) {
            user = optionalUser.get();
        } else {
            user = new User();
            user.setEmail(dto.getEmail());
            user.setCreatedAt(LocalDateTime.now()); // 신규 유저일 때만
        }

        user.setName(dto.getName());
        user.setPhone(dto.getPhone());
        user.setAddress(dto.getAddress());
        user.setPassword("SOCIAL_LOGIN");
        user.setProvider(oauthUser.get("provider"));
        user.setProviderId(oauthUser.get("providerId"));
        user.setSocialId(oauthUser.get("provider") + "_" + oauthUser.get("providerId"));
        user.setRole("U");

        userRepository.save(user);
        session.removeAttribute("oauthUser");

        return "redirect:/login";
    }

    @GetMapping("/loginSuccess")
    public String loginSuccess(@AuthenticationPrincipal OAuth2User oAuth2User, HttpSession session) {
        System.out.println("OAuth2User: " + oAuth2User.getAttributes());
        String email = oAuth2User.getAttribute("email");
        if (email == null || email.isBlank()) return "redirect:/login";
        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            String phone = user.getPhone();
            String address = user.getAddress();
            if (phone == null || phone.isBlank() || address == null || address.isBlank()) {
                session.setAttribute("oauthUser", user);
                return "redirect:/social-signup";
            }
        }
        return "redirect:/"; // or 마이페이지
    }
}
