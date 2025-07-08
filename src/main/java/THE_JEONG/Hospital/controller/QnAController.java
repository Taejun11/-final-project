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
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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
        Pageable pageable = PageRequest.of(page, 5, Sort.by(Sort.Direction.DESC, "faqId"));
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
//        파일 첨부 기능
        MultipartFile file = qnaDto.getFile();
        if (file != null && !file.isEmpty()) {
//            첨부 파일이 있을 경우 실행
            try {
                String uploadDir = "C:/upload/"; // 저장한 경로에 맞게 수정
                String originalFilename = file.getOriginalFilename();
                // 디렉토리 존재 확인 및 생성
                File directory = new File(uploadDir);
                if (!directory.exists()) {
                    directory.mkdirs();
                }

                Path savePath = Paths.get(uploadDir + originalFilename);
                file.transferTo(savePath.toFile());

                // 파일 이름을 dto에도 저장
                qnaDto.setFilename(originalFilename);

            } catch (IOException e) {
                e.printStackTrace();  // 예외 처리
            }
        }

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

//    접수된 QnA 목록 페이지 이동
    @GetMapping("/guide/qnaAnswer")
    public String qnaList(@RequestParam(defaultValue = "all") String category, Model model){
        List<QnA> qnaList;
        //        카테고리 필터링 기능
        if ("all".equals(category)){
            qnaList = qnaService.findAll();
        } else {
            qnaList = qnaService.findByCategory(category);
        }

        model.addAttribute("currentCategory", category);
        model.addAttribute("qnaList", qnaList);
        return "guide/qnaAnswer";
    }
    
//    QnA 답변 작성 페이지 이동
    @GetMapping("/guide/qnaAnswerDetail/{qnaId}")
    public String qnaAnswer(@PathVariable Integer qnaId, Model model){
        QnA qna = qnaService.findById(qnaId);
        model.addAttribute("qna", qna);
//        답변이 이미 존재하는지 확인
        QnAAnswer qnaAnswer = qnaAnswerService.findByQnAId(qnaId);
        if (qnaAnswer != null){ //답변이 이미 존재할 경우
            QnAAnswerDto answerDto = new QnAAnswerDto(qnaAnswer);
            model.addAttribute("qnaAnswer", answerDto);
//            존재하는 답변 출력
        } else { //답변이 존재하지 않을 경우
            QnAAnswerDto qnaAnswerDto = new QnAAnswerDto();
            qnaAnswerDto.setQnaId(qnaId);
            model.addAttribute("qnaAnswerForm", qnaAnswerDto);
//            답변 입력 폼 출력
        }


        return "guide/qnaAnswerDetail";
    }
//    QnA 답변 페이지에서 첨부파일 다운로드 기능
    @GetMapping("/guide/qnaDownload/{filename}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) throws IOException {
        Path filePath = Paths.get("C:/upload/") // 저장한 경로에 맞게 수정
                .resolve(filename)
                .normalize();

        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists()) {
            throw new FileNotFoundException("파일이 존재하지 않습니다: " + filename);
        }

        String encodedFilename = URLEncoder.encode(resource.getFilename(), StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedFilename + "\"")
                .body(resource);
    }
    
//    QnA 답변 작성
    @PostMapping("/guide/qnaAnswerDetail/{qnaId}")
    public String qnaAnswerPost(@PathVariable Integer qnaId, @ModelAttribute QnAAnswerDto qnaAnswerDto){
        QnA qna = qnaService.findById(qnaId);
        qnaAnswerService.save(qnaAnswerDto, qna);
        return "redirect:/guide/myQnA/" + qnaId;
    }
}
