package THE_JEONG.Hospital.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PharmacyDto {
    private String name;
    private String address;
    private String tel;
    private double xPos;  // 경도
    private double yPos;  // 위도
}
