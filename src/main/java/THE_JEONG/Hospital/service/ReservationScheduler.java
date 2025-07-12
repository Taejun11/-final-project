package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.constant.ReservationState;
import THE_JEONG.Hospital.repository.ReservationRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ReservationScheduler {
    private final ReservationRepository reservationRepository;

    // 프로그램 시작 시 즉시 실행되는 메서드
    @PostConstruct
    public void startSchedulerImmediately() {
        cancelExpiredReservations();  // 애플리케이션 시작 시 바로 실행
    }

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
