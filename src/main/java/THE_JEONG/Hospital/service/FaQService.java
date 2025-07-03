package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.dto.FaQDto;
import THE_JEONG.Hospital.entity.FaQ;
import THE_JEONG.Hospital.repository.FaQRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FaQService {
    private final FaQRepository faQRepository;
    
//    DTO -> 엔티티 변환 후 db에 저장
    public void save(@Valid FaQDto faqDto) {
        FaQ faq = faqDto.createFaQ();
        faQRepository.save(faq);
    }
//    모든 faq를 리스트 형식으로 받아오는 부분
    public List<FaQ> findAll() {
        return faQRepository.findAll();
    }
}
