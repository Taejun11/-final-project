package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.entity.AvailableSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AvailableScheduleRepository extends JpaRepository<AvailableSchedule, Long> {
    List<AvailableSchedule> findByDoctorId(Long doctorId);
}
