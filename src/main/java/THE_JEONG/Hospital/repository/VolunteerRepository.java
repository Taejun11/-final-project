package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.entity.Volunteer;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VolunteerRepository extends JpaRepository<Volunteer, Long> {
//    모든 봉사활동 프로그램을 페이지 형식으로 받아오기
//    Page<Volunteer> findAllOrderByVolunteerIdDesc();
}
