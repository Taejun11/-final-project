package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.entity.Reservation;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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
    public boolean cancelReservation(Long reservationId, String email) {
        Optional<Reservation> optional = reservationRepository.findById(reservationId);
        if (optional.isPresent()) {
            Reservation reservation = optional.get();
            if (reservation.getUser().getEmail().equals(email)) {
                reservationRepository.deleteById(reservationId);
                return true;
            }
        }
        return false;
    }

}
