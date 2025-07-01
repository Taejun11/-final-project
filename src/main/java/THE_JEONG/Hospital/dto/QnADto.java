package THE_JEONG.Hospital.dto;

import THE_JEONG.Hospital.entity.QnA;
import THE_JEONG.Hospital.entity.User;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class QnADto {

    private Integer qnaId; //문의 등록 번호

    private User user; //문의한 유저

    private String title; //문의 제목
    
    private String qnaCategory; //문의 카테고리 분류

    private String content; //문의 내용

    private LocalDateTime createdAt; //문의한 날짜

    private boolean isAnswered; //답변 상태

    public QnADto(QnA qnA) {
        this.qnaId = qnA.getQnaId();
        this.user = qnA.getUser();
        this.title = qnA.getTitle();
        this.qnaCategory = qnA.getQnaCategory();
        this.content = qnA.getContent();
        this.createdAt = qnA.getCreatedAt();
        this.isAnswered = qnA.isAnswered();
    }

    /** DTO → Entity 변환 (Builder 사용) */
    public QnA createQnA() {
        return QnA.builder()
                .qnaId(this.qnaId)
                .user(this.user)
                .title(this.title)
                .qnaCategory(this.qnaCategory)
                .content(this.content)
                .createdAt(this.createdAt)
                .isAnswered(this.isAnswered)
                .build();
    }
}
