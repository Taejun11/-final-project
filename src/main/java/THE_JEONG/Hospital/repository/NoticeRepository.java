package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.entity.Notice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    Page<Notice> findAllByOrderByCreatedDateDesc(Pageable pageable);             // 관리자 전체 조회
    Page<Notice> findByDeletedFalse(Pageable pageable);                            // 일반사용자 조회
    Page<Notice> findByDeletedTrueOrderByCreatedDateDesc(Pageable pageable);     // 삭제한 게시글 전체 조회(관리자 복구용)


    Page<Notice> findBycategoryContainingIgnoreCaseOrderByCreatedDateDesc(String category, Pageable pageable);
    Page<Notice> findBycategoryContainingIgnoreCaseAndDeletedFalseOrderByCreatedDateDesc(String category, Pageable pageable);
    Page<Notice> findByTitleContainingIgnoreCaseOrderByCreatedDateDesc(String title, Pageable pageable);
    Page<Notice> findByTitleContainingIgnoreCaseAndDeletedFalseOrderByCreatedDateDesc(String title, Pageable pageable);

}

