package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.dto.NoticeDto;
import THE_JEONG.Hospital.entity.Notice;
import THE_JEONG.Hospital.repository.NoticeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
public class NoticeService {

    private final NoticeRepository noticeRepository;

    public NoticeService(NoticeRepository articleRepository) {
        this.noticeRepository = articleRepository;
    }

    // 등록
    public void save(NoticeDto dto) {
        Notice article = dto.toEntity();
        noticeRepository.save(article);
    }

    private final String uploadDir = "src/main/resources/static/images/notice";

    public void saveNotice(Notice notice, MultipartFile file) throws IOException {
        // 2. 디렉토리 없으면 생성
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // 3. 파일 저장 처리
        if (file != null && !file.isEmpty()) {
            String originalFilename = file.getOriginalFilename();
            String storedFilename = UUID.randomUUID() + "_" + originalFilename;

            File dest = new File(directory, storedFilename);
            file.transferTo(dest);

            // 4. 엔티티에 파일명 저장
            notice.setFilename(storedFilename);
        }

        // 5. 엔티티 저장 (Repository save)
        noticeRepository.save(notice);
    }

    // 전체 조회 (관리자)
    public Page<NoticeDto> getPagedNotice(Pageable pageable) {
        return noticeRepository.findAllByOrderByCreatedDateDesc(pageable)
                .map(NoticeDto::fromEntity);
    }

    // 삭제된 글 안보이게 조회 (모든 사용자)
    public Page<NoticeDto> getAllNotice(Pageable pageable) {
        return noticeRepository.findByDeletedFalse(pageable)
                .map(Notice::fromEntity);
    }


    public void markAsDeleted(Long id) {
        Notice notice = noticeRepository.findById(id).orElseThrow();
        notice.setDeleted(true);
        noticeRepository.save(notice);
    }

    public void restoreDeleted(Long id) {
        Notice notice = noticeRepository.findById(id).orElseThrow();
        notice.setDeleted(false);
        noticeRepository.save(notice);
    }

    // 휴지통 복구 관련 메서드
    public Page<NoticeDto> getDeletedNotice(Pageable pageable) {
        return noticeRepository.findByDeletedTrueOrderByCreatedDateDesc(pageable)
                .map(NoticeDto::fromEntity);
    }

    // 언론보도 수정
    public NoticeDto findById(Long id) {
        Notice notice = noticeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 보도자료입니다."));
        return NoticeDto.fromEntity(notice);
    }

    public Page<NoticeDto> searchNotice(String searchType, String keyword, Pageable pageable, boolean isAdmin) {
        Page<Notice> result;

        switch (searchType) {
            case "category":
                result = isAdmin
                        ? noticeRepository.findBycategoryContainingIgnoreCaseOrderByCreatedDateDesc(keyword, pageable)
                        : noticeRepository.findBycategoryContainingIgnoreCaseAndDeletedFalseOrderByCreatedDateDesc(keyword, pageable);
                break;
            case "title":
                result = isAdmin
                        ? noticeRepository.findByTitleContainingIgnoreCaseOrderByCreatedDateDesc(keyword, pageable)
                        : noticeRepository.findByTitleContainingIgnoreCaseAndDeletedFalseOrderByCreatedDateDesc(keyword, pageable);
                break;
            default:
                result = noticeRepository.findByDeletedFalse(pageable); // fallback
        }

        return result.map(NoticeDto::fromEntity);
    }
}
