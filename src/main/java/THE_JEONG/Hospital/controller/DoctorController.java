package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.constant.Role;
import THE_JEONG.Hospital.dto.DoctorDto;
import THE_JEONG.Hospital.entity.*;
import THE_JEONG.Hospital.repository.*;
import THE_JEONG.Hospital.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorRepository doctorRepository;
    private final DoctorService doctorService;
    private final DepartmentRepository departmentRepository;
    private final ReservationRepository reservationRepository;
    private final DisableScheduleRepository disableScheduleRepository;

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
    public String showAddDoctorForm(Authentication authentication, Model model) {
        if (authentication == null) return "redirect:/login";

        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = customUserDetails.getUser();

        if (!user.getRole().equals(Role.A)) return "redirect:/doctors";

        model.addAttribute("departmentList", departmentRepository.findAll()); // select 박스용
        return "doctors/new";
    }

    @PostMapping("/add")
    public String registerDoctor(DoctorDto doctorDto, @RequestParam("profileImageFile") MultipartFile profileImageFile) {
        if(profileImageFile == null || profileImageFile.isEmpty()){
            return "redirect:/doctors/add?error=missingImage";
        }

        doctorDto.setProfileImageFile(profileImageFile);

        try {
            doctorService.registerDoctor(doctorDto);
        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }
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

    @GetMapping("/reservationList")
    public String reservationList(@RequestParam(value = "searchDate", required = false) String searchDateStr,
                                  @RequestParam(value = "searchName", required = false) String searchName,
                                  Authentication authentication, Model model) {
        if (authentication == null) return "redirect:/login";

        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = customUserDetails.getUser();

        if (!user.getRole().equals(Role.D)) return "redirect:/doctors";

        Doctor doctor = doctorRepository.findByEmail(user.getEmail());

        if (doctor == null) {
            return "redirect:/";
        }

        List<Reservation> reservations;

        // searchDate가 String 형태로 들어오기 때문에 LocalDate로 변환
        LocalDate searchDate = null;
        if (searchDateStr != null && !searchDateStr.isEmpty()) {
            try {
                searchDate = LocalDate.parse(searchDateStr);  // String을 LocalDate로 변환
            } catch (DateTimeParseException e) {
                // 잘못된 날짜 형식이 들어오면 예외 처리 (필요시 알림 추가 가능)
            }
        }

        if (searchDate != null) {
            // 날짜로 필터링
            reservations = reservationRepository.findByDoctorIdAndDate(doctor.getId(), searchDate);
        } else if (searchName != null && !searchName.isEmpty()) {
            // 환자명으로 필터링
            reservations = reservationRepository.findByDoctorIdAndUserNameContaining(doctor.getId(), searchName);
        } else {
            // 기본 예약 목록
            reservations = reservationRepository.findByDoctorId(doctor.getId());
        }

        model.addAttribute("reservations", reservations);

        return "doctors/reservation_List";
    }

    @GetMapping("/reservationDisability")
    public String showDisabilityForm(Authentication authentication, Model model) {
        if (authentication == null) return "redirect:/login";

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Doctor doctor = doctorRepository.findByEmail(userDetails.getUsername());

        List<DisableSchedule> schedules = disableScheduleRepository.findByDoctorId(doctor.getId());

        // 휴가 날짜만 추출 (yyyy-MM-dd 형식 문자열 리스트로)
        List<String> disableDates = schedules.stream()
                .map(s -> s.getDate().toString())
                .toList();

        model.addAttribute("disableDates", disableDates);
        model.addAttribute("doctor", doctor);
        return "doctors/reservation_disability";
    }

    @PostMapping("/reservationDisability")
    public String handleDisability(
            @RequestParam List<String> dates,
            @RequestParam String doctorEmail,
            Model model
    ) {
        Doctor doctor = doctorRepository.findByEmail(doctorEmail);

        for (String dateStr : dates) {
            LocalDate date = LocalDate.parse(dateStr);
            // 이미 등록된 휴가일이면 건너뜀
            boolean exists = disableScheduleRepository.existsByDoctorAndDate(doctor, date);
            if (!exists) {
                DisableSchedule schedule = DisableSchedule.builder()
                        .date(date)
                        .doctor(doctor)
                        .build();
                disableScheduleRepository.save(schedule);
            }
        }

        return "redirect:/myPage";
    }

    @GetMapping("/{id}/disable-dates")
    @ResponseBody
    public List<String> getDisableDates(@PathVariable Long id) {
      List<DisableSchedule> schedules = disableScheduleRepository.findByDoctorId(id);
        return schedules.stream()
        .map(schedule -> schedule.getDate().toString()) // yyyy-MM-dd
        .toList();
    }

    @GetMapping("/manage")
    public String manageDoctors(Authentication authentication, Model model) {
        // 1. 로그인 여부 확인
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        // 2. 사용자 정보 가져오기
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof CustomUserDetails customUserDetails)) {
            return "redirect:/login";
        }

        User user = customUserDetails.getUser();

        // 3. 관리자 권한 확인
        if (!user.getRole().equals(Role.A)) {
            return "redirect:/access-denied"; // 또는 "redirect:/doctors"
        }

        // 4. 전체 의사 리스트 조회
        List<Doctor> doctors = doctorRepository.findAll();
        model.addAttribute("doctors", doctors);

        return "doctors/manage";
    }

    @PostMapping("/delete/{id}")
    public String deleteDoctor(@PathVariable Long id) {
        doctorService.deleteDoctorById(id);
        return "redirect:/doctors";
    }
}
