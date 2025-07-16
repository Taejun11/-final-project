package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.entity.Department;
import THE_JEONG.Hospital.entity.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    // 진료과 이름으로 검색
    List<Doctor> findByDepartment_Name(String departmentName);

    // 이름, 진료과 이름 포함 조건으로 검색
    List<Doctor> findByNameContainingAndDepartment_NameContaining(String name, String departmentName);

    List<Doctor> findByDepartment_NameContaining(String department);

    Doctor findByEmail(String email);

    List<Doctor> findByDepartment(Department department);

    // 이름으로 검색 (페이징 지원)
    Page<Doctor> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
