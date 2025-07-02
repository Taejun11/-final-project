package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.dto.QnADto;
import THE_JEONG.Hospital.entity.CustomUserDetails;
import THE_JEONG.Hospital.entity.QnA;
import THE_JEONG.Hospital.service.QnAService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class QnAController {
    private final QnAService qnaService;

//    FaQ 페이지 이동
    @GetMapping("/guide/faq")
    public String faqHome(){
        return "guide/faq";
    }

//    QnA 홈페이지 이동
    @GetMapping("/guide/consult")
    public String qnAHome(Model model){
        return "guide/qna";
    }

//    QnA 문의작성 페이지 이동
    @GetMapping("/guide/qnaWrite")
    public String qna(Model model){
        QnADto qnaDto = new QnADto();
        // 로그인 사용자 정보 가져오기
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal(); //로그인한 사용자의 객체

            if (principal instanceof CustomUserDetails){
                CustomUserDetails userDetails = (CustomUserDetails) principal;
                qnaDto.setUserId(userDetails.getUserId());
            }
        }

        model.addAttribute("qnaForm", qnaDto);
        return "guide/qnaWrite";
    }
//    QnA 문의 작성
    @PostMapping("/guide/qnaWrite")
    public String qnaPost(@Valid @ModelAttribute QnADto qnaDto){
        qnaService.save(qnaDto);
        return "redirect:/guide/faq";
    }

//    내가 작성한 QnA 목록 페이지 이동
    @GetMapping("/guide/myQnA")
    public String myQnA(@PathVariable Integer userId, Model model){
//        List<QnA> qnaList = qnaService.findAllByUserId(userId);
//        model.addAttribute("qnaList", qnaList);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        userId = userDetails.getUser().getUserId();
        model.addAttribute("userId", userId); //  여기 꼭 추가
        return "guide/myQnA";
    }
}
