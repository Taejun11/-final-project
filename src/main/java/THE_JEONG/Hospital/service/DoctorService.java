package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.dto.DoctorDto;
import THE_JEONG.Hospital.entity.Department;
import THE_JEONG.Hospital.entity.Doctor;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.constant.Role;
import THE_JEONG.Hospital.repository.DepartmentRepository;
import THE_JEONG.Hospital.repository.DoctorRepository;
import THE_JEONG.Hospital.repository.UserRepository;
import THE_JEONG.Hospital.repository.DisableScheduleRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private DisableScheduleRepository disableScheduleRepository;

    private final String uploadDir = "C:/upload/profile/";

    public void registerDoctor(DoctorDto dto) throws IOException {
        Department dept = departmentRepository.findByName(dto.getDepartment());

        // 1. 프로필 이미지 저장
        String profileImagePath = saveProfileImage(dto.getProfileImageFile());

        // 2. Doctor 저장
        Doctor doctor = Doctor.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .position(dto.getPosition())
                .description(dto.getDescription())
                .profileImage(profileImagePath)
                .department(dept)
                .build();

        doctorRepository.save(doctor);

        // 3. User 저장
        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address("-/-/-/-")
                .gender(dto.getGender())
                .birthDate(parseDate(dto.getBirthDate()))
                .role(Role.D)  // 의사
                .password("$2a$10$F6prpBVm/2Wao5QGRkhCauHJmWkRmC1lcMSH9hVDOod928ci5Eria") // 실제로는 암호화 필요
                .createdAt(LocalDateTime.now())
                .build();

        userRepository.save(user);
    }

    private String saveProfileImage(MultipartFile file) throws IOException {
        if (file != null && !file.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path path = Paths.get(uploadDir + fileName);
            Files.createDirectories(path.getParent());
            file.transferTo(path.toFile());
            return "/images/profile/" + fileName;  // DB에 저장될 경로 (원하는 대로)
        }
        return null;
    }

    private LocalDate parseDate(String birthDateStr) {
        try {
            return LocalDate.parse(birthDateStr); // yyyy-MM-dd 형식 기대
        } catch (Exception e) {
            return null;
        }
    }

    @Transactional
    public void deleteDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id).orElse(null);
        if (doctor != null) {
            // 1. 휴가일(DisableSchedule) 삭제
            disableScheduleRepository.deleteByDoctor(doctor);
            // 2. User 삭제
            userRepository.deleteByEmail(doctor.getEmail());
            // 3. Doctor 삭제
            doctorRepository.deleteById(id);
        }
    }
    public List<Doctor> findAll() {
        return doctorRepository.findAll();
    }
    public Optional<Doctor> findByContainedName(String message) {
        return doctorRepository.findAll().stream()
                .filter(doc -> message.contains(doc.getName()))
                .findFirst();
    }

    public List<Doctor> findByDepartment(Department dept) {
        return doctorRepository.findByDepartment(dept);
    }

}