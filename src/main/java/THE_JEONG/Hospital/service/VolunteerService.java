package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.dto.VolunteerDto;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.entity.Volunteer;
import THE_JEONG.Hospital.repository.VolunteerRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.UUID;

import static THE_JEONG.Hospital.constant.VolunteerStatus.CLOSED;
import static THE_JEONG.Hospital.constant.VolunteerStatus.RECRUITING;

@Service
@RequiredArgsConstructor
public class VolunteerService {
    private final VolunteerRepository volunteerRepository;
//    봉사활동 프로그램 추가
    public void save(@Valid VolunteerDto volunteerDto){
        Volunteer volunteer = volunteerDto.createVolunteer();
        volunteerRepository.save(volunteer);
    }

//    봉사활동 프로그램 한 개 받아오기
    public Volunteer findById(Long volunteerId) {
        return volunteerRepository.findById(volunteerId).orElse(null);
    }
//    봉사활동 프로그램 전체를 페이지 형식으로 받아오기
    public Page<Volunteer> findAll(Pageable pageable) {
        return volunteerRepository.findAll(pageable);
    }

//    봉사활동 프로그램 한 개 삭제하기
    public void deleteById(Long id) {
        volunteerRepository.deleteById(id);
    }
    
//    봉사활동 신청하기
    public void applyVolunteer(Volunteer volunteer, User user){
        if (volunteer.getApplicants() == null){
            volunteer.setApplicants(new ArrayList<>());
        }
//        신청인원이 마감됐는지 확인하는 부분
        if (volunteer.getApplyCount() < volunteer.getMaxApplyCount()){
            volunteer.getApplicants().add(user);
            volunteer.setApplyCount(volunteer.getApplyCount() + 1);
//            이 신청으로 인원이 마감된 경우
            if (volunteer.getApplyCount() >= volunteer.getMaxApplyCount()){
                volunteer.setStatus(CLOSED);
            }
        }
        volunteerRepository.save(volunteer);
    }
    
//    봉사활동 취소하기
    public void cancelVolunteer(Volunteer volunteer, User user){
        volunteer.getApplicants().remove(user);
        volunteer.setApplyCount(volunteer.getApplyCount() - 1);
        if (volunteer.getApplyCount() < volunteer.getMaxApplyCount()){
            volunteer.setStatus(RECRUITING);
        }
        volunteerRepository.save(volunteer);
    }
//    봉사활동 수정하기
    public void updateVolunteer(VolunteerDto volunteerDto, Long id) {
        Volunteer volunteer = findById(id);
        volunteer.setTitle(volunteerDto.getTitle());
        volunteer.setContent(volunteerDto.getContent());
        volunteer.setApplyStartTime(volunteerDto.getApplyStartTime());
        volunteer.setApplyEndTime(volunteerDto.getApplyEndTime());
        volunteer.setStatus(volunteerDto.getStatus());
        volunteer.setMaxApplyCount(volunteerDto.getMaxApplyCount());

        if (volunteerDto.getFile() != null && !volunteerDto.getFile().isEmpty()) {
            // 파일 처리 로직 (예: 기존 파일 삭제 후 새 파일 저장)
            String filename = saveFile(volunteerDto.getFile());
            volunteer.setFilename(filename);
        }
        volunteerRepository.save(volunteer);
    }
//    봉사활동 수정 중 파일 관련
    private String saveFile(MultipartFile file) {
        // 파일이 존재하지 않으면 null 반환
        if (file == null || file.isEmpty()) {
            return null;
        }

        try {
            // 파일 이름을 원본 파일 이름에서 추출
            String originalFilename = file.getOriginalFilename();
            // 파일 이름이 존재하지 않으면 예외 처리
            if (originalFilename == null) {
                throw new IOException("파일 이름이 존재하지 않습니다.");
            }

            // 파일 저장 경로 설정 (예: C:/upload/volunteer/)
            String uploadDir = "C:/upload/volunteer/";

            // 경로에 폴더가 없다면 생성
            File directory = new File(uploadDir);
            if (!directory.exists()) {
                directory.mkdirs(); // 디렉토리 생성
            }

            // 파일 경로 생성 (파일 이름 중복 방지를 위해 UUID를 추가할 수도 있음)
            String uniqueFilename = UUID.randomUUID().toString() + "_" + originalFilename;
            Path savePath = Paths.get(uploadDir + uniqueFilename);

            // 파일 저장
            file.transferTo(savePath.toFile());

            // 저장된 파일 이름 반환 (저장 경로 포함 X)
            return uniqueFilename;

        } catch (IOException e) {
            // 예외 처리: 파일 저장 중 오류 발생 시
            e.printStackTrace();
            return null;
        }
    }

}
