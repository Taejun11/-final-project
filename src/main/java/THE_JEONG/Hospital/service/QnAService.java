package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.dto.QnADto;
import THE_JEONG.Hospital.entity.QnA;
import THE_JEONG.Hospital.repository.QnARepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QnAService {
    private final QnARepository qnaRepository;

//    DTO -> 엔티티 변환 후 db에 저장
    public void save(@Valid QnADto qnaDto) {
        QnA qna = qnaDto.createQnA();
        qnaRepository.save(qna);
    }
}
