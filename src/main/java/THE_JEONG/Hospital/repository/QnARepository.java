package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.entity.QnA;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QnARepository extends JpaRepository<QnA, Integer> {
//    List<QnA> findByUserId(Integer userId);
}
