package THE_JEONG.Hospital.dto;

import THE_JEONG.Hospital.constant.VolunteerStatus;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.entity.Volunteer;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VolunteerDto {
    private String title; //봉사활동 제목
    private String content; //프로그램 내용
    private LocalDateTime applyStartTime; //프로그램 신청 시작시간
    private LocalDateTime applyEndTime; //프로그램 신청 마감시간
    private VolunteerStatus status; //프로그램 진행 상태 (모집중, 모집완료, 진행중, 완료)
    private int applyCount; //신청 인원
    private int maxApplyCount; //신청 최대 인원
    private List<User> applicants; //신청한 유저들

    public Volunteer createVolunteer(){
        return Volunteer.builder()
                .title(this.title)
                .content(this.content)
                .applyStartTime(this.applyStartTime)
                .applyEndTime(this.applyEndTime)
                .status(this.status)
                .applyCount(this.applyCount)
                .maxApplyCount(this.maxApplyCount)
                .applicants(this.applicants)
                .build();
    }
}
