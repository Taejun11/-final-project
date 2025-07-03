package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    List<Doctor> findByDepartment(String department);

    @Query("SELECT d FROM Doctor d WHERE " +
            "(:name IS NULL OR d.name LIKE CONCAT('%', :name, '%')) AND " +
            "(:department IS NULL OR d.department LIKE CONCAT('%', :department, '%'))")
    List<Doctor> searchByCriteria(@Param("name") String name,
                                  @Param("department") String department);



}
