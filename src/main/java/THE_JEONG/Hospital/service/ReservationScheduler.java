package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.constant.ReservationState;
import THE_JEONG.Hospital.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ReservationScheduler {
    private final ReservationRepository reservationRepository;

    @Scheduled(cron = "*/1 * * * * ?")  // 1분마다 실행
    @Transactional
    public void cancelExpiredReservations() {
        LocalDate today = LocalDate.now();
        reservationRepository.findByDateBeforeAndState(today, ReservationState.R)
                .forEach(reservation -> {
                    reservation.setState(ReservationState.C);
                    reservationRepository.save(reservation);
                });
    }
}
