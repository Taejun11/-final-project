package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.entity.CustomUserDetails;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.repository.UserRepository;
import THE_JEONG.Hospital.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.time.LocalDate;
import java.util.*;

@Controller
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    private final UserRepository userRepository;

    @GetMapping("/reservation")
    public String reservationPage(Model model, Authentication authentication) {
        String email = extractEmail(authentication);
        if (email == null) return "redirect:/login";

        User user = userRepository.findByEmail(email);
        model.addAttribute("user", user);
        return "reservation";
    }

    @GetMapping("/reservation/availability")
    @ResponseBody
    public List<Map<String, Object>> getAvailability(@RequestParam String department) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            LocalDate date = LocalDate.now().plusDays(i);
            int count = reservationService.getReservationCount(date, department);
            Map<String, Object> map = new HashMap<>();
            map.put("date", date);
            map.put("reserved", count);
            map.put("limit", 5);
            result.add(map);
        }
        return result;
    }

    @PostMapping("/reservation")
    @ResponseBody
    public Map<String, String> reserve(@RequestBody Map<String, String> req, Authentication authentication) {
        String email = extractEmail(authentication);
        if (email == null) return Map.of("status", "fail", "message", "로그인이 필요합니다.");

        User user = userRepository.findByEmail(email);
        if (user == null) return Map.of("status", "fail", "message", "사용자 정보를 찾을 수 없습니다.");

        LocalDate date = LocalDate.parse(req.get("date"));
        String dept = req.get("department");

        reservationService.reserve(date, dept, user);
        return Map.of("status", "success");
    }

    // ✅ 이메일 추출을 공통 메서드로 분리 (CustomUserDetails 및 OAuth2User 모두 지원)
    private String extractEmail(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) return null;

        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails customUser) {
            return customUser.getUsername(); // 또는 customUser.getUser().getEmail()
        } else if (principal instanceof OAuth2User oauth2User) {
            return oauth2User.getAttribute("email");
        }
        return null;
    }
}
