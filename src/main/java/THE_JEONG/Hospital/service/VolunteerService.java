package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.dto.VolunteerDto;
import THE_JEONG.Hospital.entity.Volunteer;
import THE_JEONG.Hospital.repository.VolunteerRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VolunteerService {
    private final VolunteerRepository volunteerRepository;
/*//    봉사활동 프로그램 추가
    public void save(@Valid VolunteerDto volunteerDto){
        Volunteer volunteer = volunteerDto.createVolunteer();
        volunteerRepository.save(volunteer);
    }

//    봉사활동 프로그램 한 개 받아오기
    public Volunteer findById(Long volunteerId) {
        return volunteerRepository.findById(volunteerId).orElse(null);
    }
//    봉사활동 프로그램 전체를 페이지 형식으로 받아오기
    public Page<Volunteer> findByAll() {
        return volunteerRepository.findAllOrderByVolunteerIdDesc();
    }*/
}
