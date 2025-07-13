package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.dto.NoticeDto;
import THE_JEONG.Hospital.entity.Notice;
import THE_JEONG.Hospital.service.NoticeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Controller
@RequestMapping("/board")
public class NoticeController {

    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    // 리스트 (모든 사용자 접근 허용)
    @GetMapping("/notice")
    public String list(@RequestParam(defaultValue = "0") int page,
                       @PageableDefault(size = 10, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable,
                       @RequestParam(required = false) String searchType,
                       @RequestParam(required = false) String keyword,
                       Model model, Authentication authentication) {

        if (page < 0) {
            return "redirect:/board/notice?page=0";
        }

        Page<NoticeDto> noticePage;

        // 관리자 여부 확인
        boolean isAdmin = authentication != null &&
                authentication.getAuthorities().stream()
                        .anyMatch(auth -> auth.getAuthority().equals("ROLE_A"));

        if (searchType != null && keyword != null && !keyword.isBlank()) {
            noticePage = noticeService.searchNotice(searchType, keyword, pageable, isAdmin);
        } else {
            if (isAdmin) {
                noticePage = noticeService.getPagedNotice(pageable);
            } else {
                noticePage = noticeService.getAllNotice(pageable);
            }
        }


        model.addAttribute("noticePage", noticePage);
        model.addAttribute("searchType", searchType);
        model.addAttribute("keyword", keyword);
        return "board/notice";
    }

    // 등록 폼 (admin만 접근)
    @GetMapping("/notice_writeForm")
    @PreAuthorize("hasRole('A')")
    public String showForm(Model model) {
        model.addAttribute("notice", new NoticeDto());
        return "board/notice_writeForm";
    }

    // 등록 처리 (admin만 접근)
    @PostMapping("/notice/new")
    @PreAuthorize("hasRole('A')")
    public String submitForm(@ModelAttribute("notice") NoticeDto noticeDto,
                             @RequestParam("file") MultipartFile file) throws IOException {
        Notice notice = noticeDto.toEntity(); // DTO를 엔티티로 변환
        noticeService.saveNotice(notice, file); // 파일 저장 + DB 저장
        System.out.println("이 파일 이름은????????"+notice.getFilename());
        System.out.println("이 파일 경로는????????"+notice.getFilePath());
        return "redirect:/board/notice";
    }

    // 글 보기 폼 불러오기
    @GetMapping("/notice_view/{id}")
    public String viewForm(@PathVariable Long id, Model model) {
        Notice notice = noticeService.getNoticeById(id); // Entity 그대로 받아옴
        NoticeDto noticeDto = Notice.fromEntity(notice); // Entity → DTO 변환
        model.addAttribute("notice", noticeDto);
        return "board/notice_view";
    }

    // 관리자 게시글 삭제(안보이게)
    @PreAuthorize("hasRole('A')")
    @PostMapping("/notice/delete/{id}")
    public String delete(@PathVariable Long id) {
        noticeService.markAsDeleted(id);
        return "redirect:/board/notice";
    }

    // 관리자 게시글 복구(보이게)
    @PreAuthorize("hasRole('A')")
    @PostMapping("/notice/restore/{id}")
    public String restore(@PathVariable Long id) {
        noticeService.restoreDeleted(id);
        return "redirect:/board/notice";
    }

    @PreAuthorize("hasRole('A')")
    @GetMapping("/notice_trash")
    public String trashList(Pageable pageable, Model model) {
        Page<NoticeDto> noticePage = noticeService.getDeletedNotice(pageable);
        model.addAttribute("noticePage", noticePage);
        return "board/notice_trash";
    }

    @GetMapping("/notice/editForm/{id}")
    @PreAuthorize("hasRole('A')")
    public String editForm(@PathVariable Long id, Model model) {
        NoticeDto noticeDto = noticeService.findById(id);
        model.addAttribute("notice", noticeDto);
        return "board/notice_editForm";
    }

    // 등록 처리 (admin만 접근)
    @PostMapping("notice/edit/{id}")
    @PreAuthorize("hasRole('A')")
    public String submitEditForm(@ModelAttribute("notice") NoticeDto noticeDto,
                                 @RequestParam("file") MultipartFile file) throws IOException {
        Notice notice = noticeDto.toEntity(); // DTO → Entity 변환
        notice.setId(noticeDto.getId()); // id 설정 (edit이므로)

        noticeService.saveNotice(notice, file); // 파일 포함 저장
        return "redirect:/board/notice";
    }


}
