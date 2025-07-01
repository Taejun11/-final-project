package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.entity.Reservation;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.date = :date AND r.department = :dept")
    int countByDateAndDepartment(@Param("date") LocalDate date, @Param("dept") String department);

    List<Reservation> findByDateAndDepartment(LocalDate date, String department);
}
