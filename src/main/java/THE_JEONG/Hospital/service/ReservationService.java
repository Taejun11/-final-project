package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.constant.ReservationState;
import THE_JEONG.Hospital.entity.Doctor;
import THE_JEONG.Hospital.entity.Reservation;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.repository.DisableScheduleRepository;
import THE_JEONG.Hospital.repository.DoctorRepository;
import THE_JEONG.Hospital.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final DoctorRepository doctorRepository;
    private final DisableScheduleRepository disableScheduleRepository;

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

    // ✅ 상태가 '예약중(R)'인 예약만 조회
    public List<Reservation> getReservationsByUser(User user) {
        return reservationRepository.findByUserAndState(user, ReservationState.R);
    }

    // ✅ 예약 취소 로직 (본인 확인 후 상태 변경)
    public boolean cancelReservation(Long reservationId, String email) {
        Optional<Reservation> optional = reservationRepository.findById(reservationId);
        if (optional.isPresent()) {
            Reservation reservation = optional.get();
            if (reservation.getUser().getEmail().equals(email)) {
                reservation.setState(ReservationState.C); // ❗ 상태만 변경
                reservationRepository.save(reservation);  // ❗ DB에 반영
                return true;
            }
        }
        return false;
    }



    public void reserveWithDoctorAndTime(LocalDate date, String time, Doctor doctor, User user, String department) {
        Reservation reservation = Reservation.builder()
                .date(date)
                .time(time)
                .doctor(doctor)
                .user(user)
                .department(doctor.getDepartment().getName())
                .build();
        reservationRepository.save(reservation);
    }




    public Map<String, Object> getAvailabilityByDoctorAndDate(Long doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) return Map.of("error", "Doctor not found");

        boolean isDisabled = disableScheduleRepository.existsByDoctorAndDate(doctor, date);
        if (isDisabled) {
            return Map.of("disabled", true);
        }

        List<Reservation> reservations = reservationRepository.findByDoctorIdAndDate(doctorId, date);
        Map<String, Integer> times = new HashMap<>();
        for (Reservation r : reservations) {
            // "10:00:00" → "10:00" 로 변환
            String formattedTime = r.getTime().substring(0, 5);
            times.put(formattedTime, times.getOrDefault(formattedTime, 0) + 1);
        }

        return Map.of("disabled", false, "times", times);
    }



    public boolean isFullyBooked(LocalDate date, Long doctorId) {
        // 하루 예약 가능한 총 타임 수 기준
        int maxTimeSlots = 1;

        int currentReservations = reservationRepository.countByDoctorIdAndDate(doctorId, date);
        return currentReservations >= maxTimeSlots;
    }

    public List<String> getFullyBookedDates(Long doctorId) {
        LocalDate today = LocalDate.now();
        LocalDate end = today.plusMonths(1);

        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) return List.of();

        List<String> fullDates = new java.util.ArrayList<>();
        for (LocalDate date = today; !date.isAfter(end); date = date.plusDays(1)) {
            // 휴무일은 제외
            if (disableScheduleRepository.existsByDoctorAndDate(doctor, date)) continue;

            if (isFullyBooked(date, doctorId)) {
                fullDates.add(date.toString()); // "yyyy-MM-dd"
            }
        }
        return fullDates;
    }


    public boolean existsByDoctorAndDateTime(Doctor doctor, LocalDate date, String time) {
        return reservationRepository.existsByDoctorAndDateAndTime(doctor, date, time);
    }



    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll(); // 모든 예약 상태 포함 (R, C 등)
    }
}
