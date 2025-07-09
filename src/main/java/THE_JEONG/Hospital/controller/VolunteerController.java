package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.entity.FaQ;
import THE_JEONG.Hospital.entity.Volunteer;
import THE_JEONG.Hospital.service.VolunteerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class VolunteerController {
    private final VolunteerService volunteerService;

//    봉사활동 메인 페이지 이동
    @GetMapping("/volunteer/volunteerHome")
    public String volunteerHome(@RequestParam(defaultValue = "0") int page, Model model){
//        페이지 기능
/*        Pageable pageable = PageRequest.of(page, 8, Sort.by(Sort.Direction.DESC, "volunteerId"));
        Page<Volunteer> volunteers = volunteerService.findByAll();
        model.addAttribute("volunteers", volunteers);*/
        return "volunteer/volunteerHome";
    }
//    봉사활동 신청 페이지 이동
    @GetMapping("/volunteer/volunteerDetail/{volunteerId}")
    public String volunteerDetail(@PathVariable Long volunteerId, Model model){
/*        Volunteer volunteer = volunteerService.findById(volunteerId);
        model.addAttribute("volunteer", volunteer);*/
        return "volunteer/volunteerDetail";
    }
//    봉사활동 작성 페이지 이동
    @GetMapping("/volunteer/volunteerWrite")
    public String volunteerWrite(){
        return "volunteer/volunteerWrite";
    }
}
