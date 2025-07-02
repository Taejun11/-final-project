package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.repository.UserRepository;
import THE_JEONG.Hospital.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = null;

        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.User) {
            email = ((org.springframework.security.core.userdetails.User) principal).getUsername();
        } else if (principal instanceof OAuth2User) {
            email = ((OAuth2User) principal).getAttribute("email");
        }

        if (email == null) {
            return "redirect:/login";
        }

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
        if (authentication == null || !authentication.isAuthenticated()) {
            return Map.of("status", "fail", "message", "로그인이 필요합니다.");
        }

        String email = null;

        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.User) {
            email = ((org.springframework.security.core.userdetails.User) principal).getUsername();
        } else if (principal instanceof OAuth2User) {
            email = ((OAuth2User) principal).getAttribute("email");
        }

        if (email == null) {
            return Map.of("status", "fail", "message", "이메일 정보를 찾을 수 없습니다.");
        }

        User user = userRepository.findByEmail(email);
        LocalDate date = LocalDate.parse(req.get("date"));
        String dept = req.get("department");

        reservationService.reserve(date, dept, user);
        return Map.of("status", "success");
    }

}
