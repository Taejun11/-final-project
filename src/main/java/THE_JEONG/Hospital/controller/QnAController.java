package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.dto.QnADto;
import THE_JEONG.Hospital.entity.QnA;
import THE_JEONG.Hospital.service.QnAService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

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
    public String qnAHome(){
        return "guide/qna";
    }

//    QnA 문의작성 페이지 이동
    @GetMapping("/guide/qnaWrite")
    public String qnA(Model model){
        model.addAttribute("qnaForm", new QnADto(new QnA()));
        return "guide/qnaWrite";
    }
//    QnA 문의 작성
    @PostMapping("/guide/qnaWrite")
    public String qnAPost(@Valid @ModelAttribute QnADto qnaDto){
        qnaService.save(qnaDto);
        return "redirect:/guide/faq";
    }

//    내가 작성한 QnA 목록 페이지 이동
    @GetMapping("/guide/qnaWrite/{}")
    public String myQnA(){
        return "guide/myQnA";
    }
}
