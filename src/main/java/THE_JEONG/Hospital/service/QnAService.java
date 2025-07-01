package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.repository.QnARepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QnAService {
    private final QnARepository qnARepository;
}
