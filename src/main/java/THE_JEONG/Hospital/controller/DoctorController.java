package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.constant.Role;
import THE_JEONG.Hospital.dto.DoctorDto;
import THE_JEONG.Hospital.entity.Department;
import THE_JEONG.Hospital.entity.Doctor;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.repository.DepartmentRepository;
import THE_JEONG.Hospital.repository.DoctorRepository;
import THE_JEONG.Hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
    private final DepartmentRepository departmentRepository;

    private static final String UPLOAD_DIR = "src/main/resources/static/images/profile/";
    private static final String ACCESS_PATH = "/images/profile/";

    // ✅ 전체 or 진료과별 의료진 페이지
    @GetMapping
    public String listDoctors(@RequestParam(required = false) String department, Model model) {
        List<Doctor> doctors = (department != null)
                ? doctorRepository.findByDepartment_NameContaining(department)
                : doctorRepository.findAll();
        model.addAttribute("doctors", doctors);
        model.addAttribute("selectedDept", department);
        model.addAttribute("departmentList", departmentRepository.findAll()); // 선택 필터용
        return "doctors/list";
    }

    // ✅ 개별 프로필 보기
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

    // ✅ JSON by department
    @GetMapping("/by-department")
    @ResponseBody
    public List<DoctorDto> getDoctorsByDepartmentJson(@RequestParam String department) {
        return doctorRepository.findByDepartment_NameContaining(department).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // ✅ DTO 변환
    private DoctorDto convertToDto(Doctor doctor) {
        DoctorDto dto = new DoctorDto();
        dto.setId(doctor.getId());
        dto.setName(doctor.getName());
        dto.setDepartment(doctor.getDepartment().getName()); // ✅ name만
        dto.setProfileImage(doctor.getProfileImage());
        dto.setDescription(doctor.getDescription());
        return dto;
    }

    // ✅ 등록 폼 이동
    @GetMapping("/new")
    public String showAddDoctorForm(Model model) {
        model.addAttribute("departmentList", departmentRepository.findAll()); // select 박스용
        return "doctors/new";
    }

    // ✅ 등록 처리
    @PostMapping("/add")
    public String registerDoctor(
            @ModelAttribute DoctorDto dto,
            @RequestParam("profileImageFile") MultipartFile file,
            Model model
    ) {
        String profileImagePath = null;

        if (file != null && !file.isEmpty()) {
            try {
                String originalFilename = file.getOriginalFilename();
                String savedFileName = UUID.randomUUID() + "_" + originalFilename;
                Path filePath = Paths.get(UPLOAD_DIR + savedFileName);
                Files.copy(file.getInputStream(), filePath);
                profileImagePath = ACCESS_PATH + savedFileName;
            } catch (IOException e) {
                model.addAttribute("error", "이미지 업로드 실패");
                model.addAttribute("departmentList", departmentRepository.findAll());
                return "doctors/new";
            }
        }

        // 🔍 진료과 엔티티 조회
        Department dept = departmentRepository.findByName(dto.getDepartment());
        if (dept == null) {
            model.addAttribute("error", "존재하지 않는 진료과입니다.");
            model.addAttribute("departmentList", departmentRepository.findAll());
            return "doctors/new";
        }

        Doctor doctor = Doctor.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .department(dept)
                .position(dto.getPosition())
                .description(dto.getDescription())
                .profileImage(profileImagePath)
                .build();
        doctorRepository.save(doctor);

        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .gender(dto.getGender())
                .birthDate(LocalDate.parse(dto.getBirthDate()))
                .role(Role.D)
                .createdAt(LocalDateTime.now())
                .password("doctor1234") // 🔒 암호화 권장
                .build();
        userRepository.save(user);

        return "redirect:/doctors";
    }

    // ✅ 검색
    @GetMapping("/Search")
    public String searchDoctors(@RequestParam(required = false) String name,
                                @RequestParam(required = false) String department,
                                Model model) {
        List<Doctor> doctors = doctorRepository.findByNameContainingAndDepartment_NameContaining(
                name != null ? name : "",
                department != null ? department : ""
        );
        List<Department> departmentList = departmentRepository.findAll();

        model.addAttribute("doctors", doctors);
        model.addAttribute("departmentList", departmentList);
        return "doctors/Search";
    }
}
