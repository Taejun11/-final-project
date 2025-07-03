package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.entity.QnA;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QnARepository extends JpaRepository<QnA, Integer> {
//    내 qna를 리스트로 반환하는 부분 (user 엔티티에서 userId를 찾아오는 부분) 작성자: 곽태준
    List<QnA> findAllByUserUserId(Integer userId);
}
