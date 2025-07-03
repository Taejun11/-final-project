package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.dto.DoctorDto;
import THE_JEONG.Hospital.entity.Doctor;
import THE_JEONG.Hospital.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorRepository doctorRepository;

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
        dto.setBio(doctor.getDescription());
        return dto;
    }
}
