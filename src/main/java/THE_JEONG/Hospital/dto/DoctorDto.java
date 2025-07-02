package THE_JEONG.Hospital.dto;

import lombok.Data;

@Data
public class DoctorDto {
    private Long id;
    private String name;
    private String department;
    private String profileImage;  // 필요 시 이미지 URL 또는 경로
    private String bio;           // 약력/소개 등
}
