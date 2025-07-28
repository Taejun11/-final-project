package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.entity.Volunteer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VolunteerRepository extends JpaRepository<Volunteer, Long> {
//  내가 신청한 봉사활동 검색하는 부분
    List<Volunteer> findAllByApplicantsContaining(User user);
//  제목으로 봉사활동 검색하는 부분
//    Page<Volunteer> findByTitleContaining(Pageable pageable, String title);
//  db는 유지하면서 삭제하지 않은 프로그램만 검색하는 부분
    Page<Volunteer> findByDeleteYNTrue(Pageable pageable);
//  db는 유지하면서 제목으로 검색, 삭제하지 않은 프로그램만 검색하는 부분
    Page<Volunteer> findByTitleContainingAndDeleteYNTrue(Pageable pageable, String title);
}
