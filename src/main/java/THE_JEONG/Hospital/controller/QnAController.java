package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.dto.FaQDto;
import THE_JEONG.Hospital.dto.QnAAnswerDto;
import THE_JEONG.Hospital.dto.QnADto;
import THE_JEONG.Hospital.entity.CustomUserDetails;
import THE_JEONG.Hospital.entity.FaQ;
import THE_JEONG.Hospital.entity.QnA;
import THE_JEONG.Hospital.entity.QnAAnswer;
import THE_JEONG.Hospital.service.FaQService;
import THE_JEONG.Hospital.service.QnAAnswerService;
import THE_JEONG.Hospital.service.QnAService;
import THE_JEONG.Hospital.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class QnAController {
    private final QnAService qnaService;
    private final FaQService faQService;
    private final QnAAnswerService qnaAnswerService;
//    private final UserService userService;

//    FaQ 페이지 이동
    @GetMapping("/guide/faq")
    public String faqHome(@RequestParam(defaultValue = "all") String category,
                          @RequestParam(defaultValue = "0") int page, Model model){

//        페이지 기능
        Pageable pageable = PageRequest.of(page, 5);
        Page<FaQ> faqPage;

//        카테고리 필터링 기능
        if ("all".equals(category)){
            faqPage = faQService.findAllPage(pageable);
        } else {
            faqPage = faQService.findByCategory(category, pageable);
        }

//        List<FaQ> faqList = faQService.findAllList();
        model.addAttribute("faqPage", faqPage);
        model.addAttribute("currentCategory", category);
        return "guide/faq";
    }
//    FaQ 작성 페이지 이동
    @GetMapping("/guide/faqWrite")
    public String faqWrite(Model model){
        FaQDto faqDto = new FaQDto();
        model.addAttribute("faqForm", faqDto);
        return "guide/faqWrite";
    }
//    FaQ 작성
    @PostMapping("/guide/faqWrite")
    public String faqPost(@Valid @ModelAttribute FaQDto faqDto){
        faQService.save(faqDto);
        return "redirect:/guide/faq";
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
        return "redirect:/guide/myQnA";
    }

//    내가 작성한 QnA 목록 페이지 이동
    @GetMapping("/guide/myQnA")
    public String myQnA(@AuthenticationPrincipal CustomUserDetails customUserDetails, Model model){
        Integer userId = customUserDetails.getUser().getUserId();
        List<QnA> qnaList = qnaService.findAllByUserId(userId);

        model.addAttribute("qnaList", qnaList);
        return "guide/myQnA";
    }

//    내가 작성한 QnA 상세 페이지 이동
    @GetMapping("/guide/myQnA/{qnaId}")
    public String myQnADetail(@PathVariable Integer qnaId, Model model){
        QnA qna = qnaService.findById(qnaId);
        model.addAttribute("qna", qna);

        QnAAnswer qnaAnswer = qnaAnswerService.findByQnAId(qnaId);
        if (qnaAnswer != null){
            model.addAttribute("qnaAnswer", qnaAnswer);
        }

        return "guide/myQnADetail";
    }
    
//    QnA 답변 작성 페이지 이동
    @GetMapping("/guide/qnaAnswer/{qnaId}")
    public String qnaAnswer(@PathVariable Integer qnaId, Model model){
        QnA qna = qnaService.findById(qnaId);
        QnAAnswerDto qnaAnswerDto = new QnAAnswerDto();
        qnaAnswerDto.setQnaId(qnaId);

        model.addAttribute("qna", qna);
        model.addAttribute("qnaAnswerForm", qnaAnswerDto);
        return "guide/qnaAnswer";
    }
    
//    QnA 답변 작성
    @PostMapping("/guide/qnaAnswer/{qnaId}")
    public String qnaAnswerPost(@PathVariable Integer qnaId, @ModelAttribute QnAAnswerDto qnaAnswerDto){
        QnA qna = qnaService.findById(qnaId);
        qnaAnswerService.save(qnaAnswerDto, qna);
        return "redirect:/guide/myQnA/" + qnaId;
    }
}
