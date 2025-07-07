package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.dto.FaQDto;
import THE_JEONG.Hospital.entity.FaQ;
import THE_JEONG.Hospital.repository.FaQRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FaQService {
    private final FaQRepository faQRepository;
//    Page<FaQ> findAll();
    
//    DTO -> 엔티티 변환 후 db에 저장
    public void save(@Valid FaQDto faqDto) {
        FaQ faq = faqDto.createFaQ();
        faQRepository.save(faq);
    }
//    모든 faq를 리스트 형식으로 받아오는 부분    public List<FaQ> findAllList() {

    /// /        return faQRepository.findAll();
    /// /    }
//

//    모든 faq를 페이지 형식으로 받아오는 부분
    public Page<FaQ> findAllPage(Pageable pageable) {
        return faQRepository.findAll(pageable);
    }

//    카테고리 필터링하하는 부분
    public Page<FaQ> findByCategory(String category, Pageable pageable) {
        return faQRepository.findByFaqCategory(category, pageable);
    }
}
