package THE_JEONG.Hospital.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate  date;

    private String time; // 추가해야 함

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor; // 추가해야 함

    private String department;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
