package THE_JEONG.Hospital.service;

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
            times.put(r.getTime(), times.getOrDefault(r.getTime(), 0) + 1);
        }

        return Map.of("disabled", false, "times", times);
    }


}
