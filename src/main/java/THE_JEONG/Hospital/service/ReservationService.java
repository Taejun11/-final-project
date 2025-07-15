package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.constant.ReservationState;
import THE_JEONG.Hospital.entity.Doctor;
import THE_JEONG.Hospital.entity.Reservation;
import THE_JEONG.Hospital.entity.Schedule;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.repository.DisableScheduleRepository;
import THE_JEONG.Hospital.repository.DoctorRepository;
import THE_JEONG.Hospital.repository.ReservationRepository;
import THE_JEONG.Hospital.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ScheduleRepository scheduleRepository;
    private final ReservationRepository reservationRepository;
    private final DoctorRepository doctorRepository;
    private final DisableScheduleRepository disableScheduleRepository;

    public void reserve(LocalDate date, String department, User user) {
        Reservation reservation = Reservation.builder()
                .date(date)
                .department(department)
                .user(user)
                .build();
        reservationRepository.save(reservation);
    }

    public int getReservationCount(LocalDate date, String department) {
        return reservationRepository.countByDateAndDepartment(date, department);
    }

    // ✅ 상태가 '예약중(R)'인 예약만 조회
    public List<Reservation> getReservationsByUser(User user) {
        return reservationRepository.findByUserAndState(user, ReservationState.R);
    }

    // ✅ 예약 취소 로직 (본인 확인 후 상태 변경)
    public boolean cancelReservation(Long reservationId, String email) {
        Optional<Reservation> optional = reservationRepository.findById(reservationId);
        if (optional.isPresent()) {
            Reservation reservation = optional.get();
            if (reservation.getUser().getEmail().equals(email)) {
                reservation.setState(ReservationState.C); // ❗ 상태만 변경
                reservationRepository.save(reservation);  // ❗ DB에 반영
                return true;
            }
        }
        return false;
    }



    public void reserveWithDoctorAndTime(LocalDate date, String time, Doctor doctor, User user, String department) {
        Reservation reservation = Reservation.builder()
                .date(date)
                .time(time)
                .doctor(doctor)
                .user(user)
                .department(doctor.getDepartment().getName())
                .build();
        reservationRepository.save(reservation);
    }



    public Map<String, Object> getAvailabilityByDoctorAndDate(Long doctorId, LocalDate date) {
        Map<String, Object> result = new HashMap<>();

        // 1. 휴가 여부 확인
        boolean isHoliday = disableScheduleRepository.existsByDoctorIdAndDate(doctorId, date);
        result.put("isHoliday", isHoliday);
        if (isHoliday) {
            result.put("times", Collections.emptyList());
            return result;
        }

        // 2. 요일 구하기
        String dayOfWeek = getKoreanDayOfWeek(date.getDayOfWeek());

        // 3. 의사 스케줄 조회
        List<Schedule> schedules = scheduleRepository.findByDoctorIdAndDayOfWeek(doctorId, dayOfWeek);

        // 4. 해당 날짜 예약된 시간 조회
        List<String> reservedTimes = reservationRepository.findTimeByDoctorIdAndDate(doctorId, date);

        // 5. 가능한 시간 계산
        List<String> availableTimes = new ArrayList<>();
        for (Schedule s : schedules) {
            LocalTime start = s.getStartTime();
            LocalTime end = s.getEndTime();
            for (LocalTime t = start; t.isBefore(end); t = t.plusMinutes(30)) {
                String timeStr = t.toString().substring(0,5);
                if (!reservedTimes.contains(timeStr)) {
                    availableTimes.add(timeStr);
                }
            }
        }

        result.put("times", availableTimes);
        return result;
    }

    // 기존 private -> public 으로 변경
    public String getKoreanDayOfWeek(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case MONDAY -> "월";
            case TUESDAY -> "화";
            case WEDNESDAY -> "수";
            case THURSDAY -> "목";
            case FRIDAY -> "금";
            case SATURDAY -> "토";
            case SUNDAY -> "일";
        };
    }

    // 의사 휴가 여부 public 메서드
    public boolean isHoliday(Long doctorId, LocalDate date) {
        return disableScheduleRepository.existsByDoctorIdAndDate(doctorId, date);
    }

    // 예약된 시간 리스트 반환
    public List<String> getReservedTimes(Long doctorId, LocalDate date) {
        return reservationRepository.findTimeByDoctorIdAndDate(doctorId, date);
    }


    public boolean isFullyBooked(LocalDate date, Long doctorId) {
        // 하루 예약 가능한 총 타임 수 기준
        int maxTimeSlots = 1;

        int currentReservations = reservationRepository.countByDoctorIdAndDate(doctorId, date);
        return currentReservations >= maxTimeSlots;
    }

    public List<String> getFullyBookedDates(Long doctorId) {
        LocalDate today = LocalDate.now();
        LocalDate end = today.plusMonths(1);

        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) return List.of();

        List<String> fullDates = new java.util.ArrayList<>();
        for (LocalDate date = today; !date.isAfter(end); date = date.plusDays(1)) {
            // 휴무일은 제외
            if (disableScheduleRepository.existsByDoctorAndDate(doctor, date)) continue;

            if (isFullyBooked(date, doctorId)) {
                fullDates.add(date.toString()); // "yyyy-MM-dd"
            }
        }
        return fullDates;
    }


    public boolean existsByDoctorAndDateTime(Doctor doctor, LocalDate date, String time) {
        return reservationRepository.existsByDoctorAndDateAndTime(doctor, date, time);
    }



    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll(); // 모든 예약 상태 포함 (R, C 등)
    }
    public List<String> getAvailableTimes(Long doctorId, LocalDate date) {
        // 1. 휴가 체크
        boolean isHoliday = disableScheduleRepository.existsByDoctorIdAndDate(doctorId, date);
        if (isHoliday) {
            return List.of(); // 휴가면 예약 불가
        }

        // 2. 요일 구하기
        String dayOfWeek = getKoreanDayOfWeek(date.getDayOfWeek());

        // 3. 진료 가능 시간 구간 조회
        List<Schedule> schedules = scheduleRepository.findByDoctorIdAndDayOfWeek(doctorId, dayOfWeek);

        // 4. 이미 예약된 시간 조회 (state='R'만)
        List<String> reservedTimes = reservationRepository.findTimeByDoctorIdAndDate(doctorId, date);

        // 5. 대한민국 현지 시간 기준 3시간 이전 마감 처리
        ZoneId seoulZone = ZoneId.of("Asia/Seoul");
        ZonedDateTime nowKST = ZonedDateTime.now(seoulZone);
        boolean isToday = date.equals(nowKST.toLocalDate());
        LocalTime cutoffTime = nowKST.toLocalTime().plusHours(3);

        List<String> availableTimes = new ArrayList<>(); // ✅ 선언 위치 주의!

        for (Schedule s : schedules) {
            LocalTime start = s.getStartTime();
            LocalTime end = s.getEndTime();
            for (LocalTime t = start; t.isBefore(end); t = t.plusMinutes(30)) {
                String timeStr = t.toString().substring(0,5);
                if (isToday && t.isBefore(cutoffTime)) {
                    continue;
                }
                if (!reservedTimes.contains(timeStr)) {
                    availableTimes.add(timeStr);
                }
            }
        }
        return availableTimes;
    }
}