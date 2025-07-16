package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.entity.DisableSchedule;
import THE_JEONG.Hospital.entity.Doctor;
import THE_JEONG.Hospital.repository.DisableScheduleRepository;
import THE_JEONG.Hospital.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final DisableScheduleRepository disableScheduleRepository;
    private final DoctorRepository doctorRepository;

    // 페이징된 의사 목록 조회 (이름순 정렬, 검색 기능 포함)
    public Page<Doctor> getDoctorsWithPaging(String searchName, Pageable pageable) {
        if (searchName != null && !searchName.trim().isEmpty()) {
            return doctorRepository.findByNameContainingIgnoreCase(searchName.trim(), pageable);
        } else {
            return doctorRepository.findAll(pageable);
        }
    }

    // 모든 의사들의 진료 불가능일 조회 (페이징된 의사 목록에 대해서만)
    public Map<Long, List<LocalDate>> getDoctorDisableDatesForPage(Page<Doctor> doctorPage) {
        Map<Long, List<LocalDate>> result = new HashMap<>();
        
        for (Doctor doctor : doctorPage.getContent()) {
            List<DisableSchedule> schedules = disableScheduleRepository.findByDoctorId(doctor.getId());
            List<LocalDate> dates = schedules.stream()
                    .map(DisableSchedule::getDate)
                    .collect(Collectors.toList());
            result.put(doctor.getId(), dates);
        }
        
        return result;
    }

    // 모든 의사들의 진료 불가능일 조회 (기존 메서드 - 전체 조회용)
    public Map<Long, List<LocalDate>> getAllDoctorDisableDates() {
        List<Doctor> doctors = doctorRepository.findAll();
        Map<Long, List<LocalDate>> result = new HashMap<>();
        
        for (Doctor doctor : doctors) {
            List<DisableSchedule> schedules = disableScheduleRepository.findByDoctorId(doctor.getId());
            List<LocalDate> dates = schedules.stream()
                    .map(DisableSchedule::getDate)
                    .collect(Collectors.toList());
            result.put(doctor.getId(), dates);
        }
        
        return result;
    }

    // 특정 의사의 진료 불가능일 조회 (문자열 리스트로 반환)
    public List<String> getDoctorDisableDates(Long doctorId) {
        List<DisableSchedule> schedules = disableScheduleRepository.findByDoctorId(doctorId);
        return schedules.stream()
                .map(schedule -> schedule.getDate().toString())
                .collect(Collectors.toList());
    }

    // 의사의 진료 불가능일 추가
    @Transactional
    public void addDisableDates(Long doctorId, List<String> dateStrings) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("의사를 찾을 수 없습니다."));

        for (String dateStr : dateStrings) {
            LocalDate date = LocalDate.parse(dateStr);
            
            // 이미 등록된 날짜인지 확인
            if (!disableScheduleRepository.existsByDoctorAndDate(doctor, date)) {
                DisableSchedule schedule = DisableSchedule.builder()
                        .date(date)
                        .doctor(doctor)
                        .build();
                disableScheduleRepository.save(schedule);
            }
        }
    }

    // 의사의 진료 불가능일 삭제
    @Transactional
    public void removeDisableDates(Long doctorId, List<String> dateStrings) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("의사를 찾을 수 없습니다."));

        for (String dateStr : dateStrings) {
            LocalDate date = LocalDate.parse(dateStr);
            List<DisableSchedule> schedules = disableScheduleRepository.findByDoctorId(doctorId);
            
            schedules.stream()
                    .filter(schedule -> schedule.getDate().equals(date))
                    .findFirst()
                    .ifPresent(disableScheduleRepository::delete);
        }
    }

    // 의사의 모든 진료 불가능일 삭제
    @Transactional
    public void removeAllDisableDates(Long doctorId) {
        List<DisableSchedule> schedules = disableScheduleRepository.findByDoctorId(doctorId);
        disableScheduleRepository.deleteAll(schedules);
    }
} 