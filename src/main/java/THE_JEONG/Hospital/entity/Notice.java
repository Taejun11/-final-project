package THE_JEONG.Hospital.entity;

import THE_JEONG.Hospital.dto.NoticeDto;
import THE_JEONG.Hospital.dto.PressDto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "notice")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Notice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String category;   // 분류: 공지, 이벤트, 기능추가 등

    @Column(nullable = false)
    private String title;      // 제목

    @Lob
    @Column(columnDefinition = "TEXT")
    private String content;    // 내용

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdDate;  // 등록일 (최초 한 번만 설정)

    @LastModifiedDate
    private LocalDateTime modifiedDate; // 수정일 (수정 시마다 갱신)

    @Column(nullable = false)
    private boolean deleted = false;

    // 파일 업로드 관련
    private String filename;   // 원본 파일명
    private String filePath;   // 서버 저장 경로

    public static NoticeDto fromEntity(Notice notice) {
        return new NoticeDto(
                notice.getId(),
                notice.getCategory(),
                notice.getTitle(),
                notice.getContent(),
                notice.getCreatedDate(),
                notice.getModifiedDate(),
                notice.isDeleted(),
                notice.getFilename(),
                notice.getFilePath()
        );
    }
}

