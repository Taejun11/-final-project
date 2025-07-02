package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.entity.Reservation;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;

    public void reserve(LocalDate date, String department, User user) {
        Reservation reservation = Reservation.builder()
                .date(date)
                .department(department)
                .user(user)
                .build();
        reservationRepository.save(reservation);
    }

    public int getReservationCount(LocalDate date, String department) {
        return reservationRepository.countByDateAndDepartment(date, department);
    }

    public List<Reservation> getReservationsByUser(User user) {
        return reservationRepository.findByUser(user);
    }
}
