package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.repository.UserRepository;
import THE_JEONG.Hospital.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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
    public String reservationPage(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername());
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
    public Map<String, String> reserve(@RequestBody Map<String, String> req, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername());
        LocalDate date = LocalDate.parse(req.get("date"));
        String dept = req.get("department");
        reservationService.reserve(date, dept, user);
        return Collections.singletonMap("status", "success");
    }
}
