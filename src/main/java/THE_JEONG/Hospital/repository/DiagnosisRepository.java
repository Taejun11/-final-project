package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.entity.Diagnosis;
import THE_JEONG.Hospital.entity.Reservation;
import THE_JEONG.Hospital.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiagnosisRepository extends JpaRepository<Diagnosis,Long> {
    Diagnosis findByReservation(Reservation reservation);
}
