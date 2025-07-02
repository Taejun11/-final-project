package THE_JEONG.Hospital.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // 의사 이름

    private String department; // 진료과 (ex: 내과, 정형외과)

    private String phone; // 연락처 (선택)

    private String email; // 이메일 (선택)

    private String position; // 직책 (ex: 과장, 전문의 등)

    private String profileImage; // 프로필 사진 경로 (선택)

    private String description; // 소개글 (선택)
}
