package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.constant.ReservationState;
import THE_JEONG.Hospital.entity.Doctor;
import THE_JEONG.Hospital.entity.Reservation;
import THE_JEONG.Hospital.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    int countByDateAndDepartment(LocalDate date, String department); // 예약수 집계

    List<Reservation> findByUser(User user);                          // 사용자별 예약 조회

    List<Reservation> findByDoctorIdAndDate(Long doctorId, LocalDate date);

    List<Reservation> findByDoctorId(Long doctorId);

    List<Reservation> findByDoctorIdAndUserNameContaining(Long id, String searchName);

    boolean existsByDoctorAndDateAndTime(Doctor doctor, LocalDate date, String time);

    int countByDoctorIdAndDate(Long doctorId, LocalDate date);

    List<Reservation> findByUser_UserId(Integer userId);

    List<Reservation> findByUserAndState(User user, ReservationState reservationState);

    List<Reservation> findByDateBeforeAndState(LocalDate today, ReservationState reservationState);

    @Query("SELECT r.time FROM Reservation r WHERE r.doctor.id = :doctorId AND r.date = :date AND r.state = 'R'")
    List<String> findTimeByDoctorIdAndDate(@org.springframework.data.repository.query.Param("doctorId") Long doctorId,
                                           @org.springframework.data.repository.query.Param("date") LocalDate date);

    void deleteByUser(User user);

    boolean existsByDoctorIdAndDateAndTimeAndStateIn(Long doctorId, LocalDate date, String time, List<ReservationState> state);

    void deleteByDoctor(Doctor doctor);
}