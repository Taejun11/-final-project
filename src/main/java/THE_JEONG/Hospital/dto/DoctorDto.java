package THE_JEONG.Hospital.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class DoctorDto {
    private Long id;
    private String name;
    private String department;
    private String profileImage;  // 이미지 경로 또는 URL
    private String description;   // 소개글 (bio → description으로 통일)
    private String phone;
    private String email;
    private String position;

    // 추가 필드들
    private String gender;
    private String birthdate;
    private String address;

    //이미지
    private MultipartFile profileImageFile;
}
