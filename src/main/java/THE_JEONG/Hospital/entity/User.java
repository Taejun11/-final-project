package THE_JEONG.Hospital.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer userId;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(length = 255)
    private String address;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(length = 20)
    private String phone;

    @Column(nullable = false, columnDefinition = "ENUM('U', 'D', 'A')")
    private String role;  // 손님(U), 의사(D), 관리자(A)

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 소셜 로그인 관련
    private String provider;     // ex: google, kakao
    private String providerId;   // ex: 1234567890
    private String socialId;     // ex: google_1234567890
}
