package THE_JEONG.Hospital.repository;

import THE_JEONG.Hospital.entity.QnAAnswer;
import org.hibernate.type.descriptor.converter.spi.JpaAttributeConverter;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QnAAnswerRepository extends JpaRepository<QnAAnswer, Integer> {
}
