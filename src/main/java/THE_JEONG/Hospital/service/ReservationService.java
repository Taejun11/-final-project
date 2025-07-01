package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.entity.Reservation;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;

    public int getReservationCount(LocalDate date, String dept) {
        return reservationRepository.countByDateAndDepartment(date, dept);
    }

    public void reserve(LocalDate date, String dept, User user) {
        int limit = 10; // 예약인원수 제한
        if (getReservationCount(date, dept) >= limit) {
            throw new IllegalStateException("해당 날짜 예약이 마감되었습니다.");
        }

        Reservation reservation = Reservation.builder()
                .date(date)
                .department(dept)
                .user(user)
                .build();

        reservationRepository.save(reservation);
    }
}
