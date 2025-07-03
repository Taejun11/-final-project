package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.constant.Role;
import THE_JEONG.Hospital.dto.DoctorDto;
import THE_JEONG.Hospital.entity.Doctor;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.repository.DoctorRepository;
import THE_JEONG.Hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    // 저장 경로 상수 정의 (Controller에 선언)
    private static final String UPLOAD_DIR = "src/main/resources/static/images/profile/";
    private static final String ACCESS_PATH = "/images/profile/";

    // ✅ 전문의 검색 페이지
    @GetMapping("/Search")
    public String searchSpecialists(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String department,
            Model model
    ) {
        // 빈 문자열이면 null 처리
        name = (name != null && !name.trim().isEmpty()) ? name : null;
        department = (department != null && !department.trim().isEmpty()) ? department : null;

        List<Doctor> doctors = doctorRepository.searchByCriteria(name, department);
        model.addAttribute("doctors", doctors);
        return "doctors/Search"; // templates/doctors/search.html
    }

    // ✅ 전체 or 진료과별 의료진 페이지
    @GetMapping
    public String listDoctors(@RequestParam(required = false) String department, Model model) {
        List<Doctor> doctors = (department != null)
                ? doctorRepository.findByDepartment(department)
                : doctorRepository.findAll();
        model.addAttribute("doctors", doctors);
        model.addAttribute("selectedDept", department);
        return "doctors/list";
    }

    // ✅ 개별 프로필 보기 페이지 - 숫자 id만 매핑
    @GetMapping("/{id:\\d+}")
    public String viewDoctor(@PathVariable Long id, Model model) {
        Doctor doctor = doctorRepository.findById(id).orElse(null);
        if (doctor == null) return "redirect:/doctors";
        model.addAttribute("doctor", doctor);
        return "doctors/view";
    }

    // ✅ JSON 전체
    @GetMapping("/all")
    @ResponseBody
    public List<DoctorDto> getAllDoctorsJson() {
        return doctorRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // ✅ JSON 필터
    @GetMapping("/by-department")
    @ResponseBody
    public List<DoctorDto> getDoctorsByDepartmentJson(@RequestParam String department) {
        return doctorRepository.findByDepartment(department).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private DoctorDto convertToDto(Doctor doctor) {
        DoctorDto dto = new DoctorDto();
        dto.setId(doctor.getId());
        dto.setName(doctor.getName());
        dto.setDepartment(doctor.getDepartment());
        dto.setProfileImage(doctor.getProfileImage());
        dto.setDescription(doctor.getDescription());
        return dto;
    }

    // 의료진 등록 페이지 이동
    @GetMapping("/new")
    public String showAddDoctorForm() {
        return "doctors/new";
    }

    @PostMapping("/add")
    public String registerDoctor(MultipartHttpServletRequest request, @ModelAttribute DoctorDto dto,
                                 Model model) {
        // 업로드된 파일 확인
        int fileCount = request.getFileMap().size();

        // 파일 수 제한 (예: 1개 파일만 허용)
        if (fileCount > 1) {
            model.addAttribute("error", "파일은 1개만 업로드 가능합니다.");
            return "doctors/new"; // 다시 폼으로 돌아가기
        }

        // 파일 처리 로직
        MultipartFile file = request.getFile("profileImageFile");

        // 프로필 이미지 저장
        String profileImagePath = null;
        if (file != null && !file.isEmpty()) {
            try {
                String originalFilename = file.getOriginalFilename(); // 파일 이름 가져오기
                String savedFileName = UUID.randomUUID() + "_" + originalFilename; // 고유 이름 생성
                Path filePath = Paths.get(UPLOAD_DIR + savedFileName); // 저장할 경로 설정
                Files.copy(file.getInputStream(), filePath); // 파일 저장

                profileImagePath = ACCESS_PATH + savedFileName; // 파일 경로 설정
            } catch (IOException e) {
                e.printStackTrace();
                model.addAttribute("error", "이미지 업로드 실패");
                return "doctors/new"; // 파일 업로드 실패시 다시 폼으로 돌아가기
            }
        }

        // doctor 테이블 저장
        Doctor doctor = Doctor.builder()
                .name(dto.getName())
                .department(dto.getDepartment())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .position(dto.getPosition())
                .profileImage(profileImagePath)
                .description(dto.getDescription())
                .build();
        doctorRepository.save(doctor);

        // users 테이블 저장
        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .gender(dto.getGender())
                .birthDate(LocalDate.parse(dto.getBirthdate()))
                .role(Role.D) // 'D' = Doctor
                .createdAt(LocalDateTime.now())
                .password("doctor1234") // 기본값 or random 생성 → 이후 변경 유도
                .provider(null)
                .providerId(null)
                .socialId(null)
                .build();
        userRepository.save(user);

        return "redirect:/doctors"; // 등록 후 목록으로 이동
    }
}
