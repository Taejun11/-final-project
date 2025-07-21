package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.entity.Department;
import THE_JEONG.Hospital.entity.Doctor;
import THE_JEONG.Hospital.entity.Schedule;
import THE_JEONG.Hospital.service.DepartmentService;
import THE_JEONG.Hospital.service.DoctorService;
import THE_JEONG.Hospital.service.ReservationService;
import THE_JEONG.Hospital.service.ScheduleService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@RestController
@RequiredArgsConstructor
public class ChatController {
    @Value("${openai.api.key}")
    private String openaiApiKey;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DepartmentService departmentService;
    private final DoctorService doctorService;
    private final ScheduleService scheduleService;
    private final ReservationService reservationService;

    @PostMapping("/chat")
    public ResponseEntity<?> chatWithGPT(@RequestBody Map<String, Object> request) {
        String userMessage = extractUserMessage(request);
        String normalizedMsg = userMessage.replaceAll("\\s+", ""); // 모든 공백 제거

        // "예약" 관련 키워드 안내
        if (normalizedMsg.contains("예약")) {
            String reservationUrl = "/reservation";
            String reply =
                    "🩺 <b>진료 예약 안내</b>\n\n" +
                            "진료 예약은 아래 링크에서 간편하게 하실 수 있습니다.\n" +
                            "👉 <a href='" + reservationUrl + "'>예약 바로가기</a>\n\n" +
                            "<b>예약 방법 안내</b>\n" +
                            "1️⃣ 진료과, 의사, 날짜를 선택해 주세요.\n" +
                            "2️⃣ <b>예약 가능한 시간</b>만 선택할 수 있습니다.\n" +
                            "3️⃣ 예약 완료 후 <b>마이페이지</b>에서 예약 내역을 확인하실 수 있습니다.\n" +
                            "4️⃣ 예약 취소도 마이페이지에서 가능합니다.\n" +
                            "5️⃣ 예약 시간은 <b>30분 단위</b>로만 가능합니다.\n" +
                            "6️⃣ <b>현재 시각 기준 2시간 이내</b>의 시간은 예약이 마감됩니다.\n\n" +
                            "예시) <b>김민수 선생님 18일 진료표</b>처럼 입력하시면 빠르게 진료가능 시간을 안내받으실 수 있습니다.";
            Map<String, Object> response = Map.of(
                    "template", Map.of(
                            "outputs", List.of(
                                    Map.of("simpleText", Map.of("text", reply))
                            )
                    )
            );
            return ResponseEntity.ok(response);
        }

        // "주차" 키워드 안내
        if (normalizedMsg.contains("주차")) {
            String parkingUrl = "/guide/parking";
            String reply =
                    "🚗 <b>병원 주차 안내</b>\n\n" +
                            "병원 방문 시 주차장 이용이 가능합니다.\n" +
                            "👉 <a href='" + parkingUrl + "'>주차 안내 바로가기</a>\n\n" +
                            "• 주차 위치, 이용 시간, 요금 등 자세한 정보는 안내 페이지를 참고해 주세요.";
            Map<String, Object> response = Map.of(
                    "template", Map.of(
                            "outputs", List.of(
                                    Map.of("simpleText", Map.of("text", reply))
                            )
                    )
            );
            return ResponseEntity.ok(response);
        }

        // "약국" 또는 "약" 키워드 안내
        if (normalizedMsg.contains("약국")) {
            String pharmacyUrl = "/guide/pharmacy_map";
            String reply =
                    "💊 <b>인근 약국 안내</b>\n\n" +
                            "진료 후 편리하게 이용하실 수 있는 인근 약국 정보를 안내해 드립니다.\n" +
                            "👉 <a href='" + pharmacyUrl + "'>약국 안내 바로가기</a>\n\n" +
                            "• 위치, 운영 시간 등 상세 정보는 안내 페이지에서 확인해 주세요.";
            Map<String, Object> response = Map.of(
                    "template", Map.of(
                            "outputs", List.of(
                                    Map.of("simpleText", Map.of("text", reply))
                            )
                    )
            );
            return ResponseEntity.ok(response);
        }

        // "진료 시간" 키워드 안내 (하드코딩)
        if (normalizedMsg.contains("진료시간")) {
            String reply =
                    "⏰ <b>진료 시간 안내</b>\n\n" +
                    "평일: 09:00 ~ 18:30\n" +
                    "주말: 09:00 ~ 16:30\n" +
                    "점심시간: 12:00 ~ 14:00\n" +
                    "\n※ 진료 예약 및 내원 시 참고해 주세요.";
            Map<String, Object> response = Map.of(
                    "template", Map.of(
                            "outputs", List.of(
                                    Map.of("simpleText", Map.of("text", reply))
                            )
                    )
            );
            return ResponseEntity.ok(response);
        }

        // [우선순위 상향] 2. 진료시간표 시간 안내 (예: "김민수16일 진료표" 등 띄어쓰기 없이도 인식)
        LocalDate today = LocalDate.now();
        if (normalizedMsg.contains("진료표")) {
            String doctorName = null;
            for (Doctor doc : doctorService.findAll()) {
                if (normalizedMsg.contains(doc.getName())) {
                    doctorName = doc.getName();
                    break;
                }
            }
            // 날짜 파싱: yyyy-MM-dd 또는 n일
            LocalDate date = null;
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{1,2})일").matcher(normalizedMsg);
            if (m.find()) {
                int day = Integer.parseInt(m.group(1));
                date = LocalDate.of(today.getYear(), today.getMonthValue(), day);
            }
            java.util.regex.Matcher m2 = java.util.regex.Pattern.compile("(\\d{4}-\\d{2}-\\d{2})").matcher(normalizedMsg);
            if (m2.find()) {
                date = LocalDate.parse(m2.group(1));
            }
            if (date == null) date = today;
            if (doctorName != null && date != null) {
                Optional<Doctor> doctorOpt = doctorService.findByContainedName(doctorName);
                if (doctorOpt.isPresent()) {
                    Doctor doctor = doctorOpt.get();
                    // 1. 휴가 체크
                    boolean isHoliday = reservationService.isHoliday(doctor.getId(), date);
                    // 2. 요일 구하기
                    String dayOfWeek = reservationService.getKoreanDayOfWeek(date.getDayOfWeek());
                    // 3. 진료 가능 시간 구간 조회
                    List<Schedule> schedules = scheduleService.getByDoctor(doctor).stream()
                            .filter(s -> s.getDayOfWeek().equals(dayOfWeek))
                            .toList();
                    // 4. 전체 시간 슬롯 생성
                    List<String> allSlots = new ArrayList<>();
                    for (Schedule s : schedules) {
                        LocalTime start = s.getStartTime();
                        LocalTime end = s.getEndTime();
                        for (LocalTime t = start; t.isBefore(end); t = t.plusMinutes(30)) {
                            allSlots.add(t.toString().substring(0, 5));
                        }
                    }
                    // 5. 이미 예약된 시간, 마감 시간 조회
                    List<String> reservedTimes = reservationService.getReservedTimes(doctor.getId(), date);
                    List<String> availableTimes = reservationService.getAvailableTimes(doctor.getId(), date);
                    // 6. 안내 메시지 생성
                    StringBuilder reply = new StringBuilder();
                    reply.append("⏰ <b>진료 가능 시간 안내</b>\n\n");
                    reply.append(doctor.getName()).append(" 선생님의 ").append(date).append(" 예약 가능 시간표입니다.\n");
                    reply.append("(🟢 예약 가능, 🔴 예약 불가, 🔵 점심시간)\n");
                    reply.append("────────────────────\n");
                    if (allSlots.isEmpty() || isHoliday) {
                        reply.append("🔴 예약 가능한 시간이 없습니다(휴가 또는 모두 예약됨).\n");
                    } else {
                        int col = 4;
                        for (int i = 0; i < allSlots.size(); i++) {
                            String slot = allSlots.get(i);
                            int hour = Integer.parseInt(slot.substring(0, 2));
                            boolean isLunch = (hour == 12 || hour == 13);
                            if (isLunch) {
                                reply.append("🔵 ");
                                reply.append(String.format("%-5s", slot));
                            } else if (availableTimes.contains(slot)) {
                                reply.append("🟢 ");
                                reply.append(String.format("%-5s", slot));
                            } else {
                                reply.append("🔴 ");
                                reply.append(String.format("%-5s", slot));
                            }
                            if ((i + 1) % col == 0) {
                                reply.append("\n");
                            }
                        }
                        reply.append("\n────────────────────");
                        String reservationUrl = String.format(
                                "/reservation?dept=%s&doctorId=%d&doctorName=%s&doctorImage=%s&date=%s",
                                doctor.getDepartment().getName(), doctor.getId(), doctor.getName(), doctor.getProfileImage(), date.toString()
                        );
                        reply.append(String.format("\n👉 <a href='%s'>%s 선생님 예약하기</a>", reservationUrl, doctor.getName()));
                    }
                    Map<String, Object> response = Map.of(
                            "template", Map.of(
                                    "outputs", List.of(
                                            Map.of("simpleText", Map.of("text", reply.toString().trim()))
                                    )
                            )
                    );
                    return ResponseEntity.ok(response);
                }
            }
        }

        // 1. 진료 가능 시간 버튼 클릭 시 안내 (예약/휴가 반영)
        if (userMessage.contains("진료 가능 시간")) {
            String doctorName = null;
            for (Doctor doc : doctorService.findAll()) {
                if (userMessage.contains(doc.getName())) {
                    doctorName = doc.getName();
                    break;
                }
            }
            if (doctorName != null) {
                Optional<Doctor> doctorOpt = doctorService.findByContainedName(doctorName);
                if (doctorOpt.isPresent()) {
                    Doctor doctor = doctorOpt.get();
                    List<String> availableTimes = reservationService.getAvailableTimes(doctor.getId(), today);
                    StringBuilder reply = new StringBuilder();
                    reply.append(doctor.getName()).append(" 선생님 오늘(").append(today).append(") 예약 가능 시간:\n");
                    if (availableTimes.isEmpty()) {
                        reply.append("예약 가능한 시간이 없습니다(휴가 또는 모두 예약됨).");
                    } else {
                        for (String t : availableTimes) {
                            reply.append(t).append(" ");
                        }
                    }
                    Map<String, Object> response = Map.of(
                            "template", Map.of(
                                    "outputs", List.of(
                                            Map.of("simpleText", Map.of("text", reply.toString().trim()))
                                    )
                            )
                    );
                    return ResponseEntity.ok(response);
                }
            }
        }

        // 3. 특정 의사 이름 포함 → 예약 링크 응답
        // 날짜 파싱
        LocalDate linkDate = null;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{1,2})일").matcher(normalizedMsg);
        if (m.find()) {
            int day = Integer.parseInt(m.group(1));
            linkDate = LocalDate.of(today.getYear(), today.getMonthValue(), day);
        }
        java.util.regex.Matcher m2 = java.util.regex.Pattern.compile("(\\d{4}-\\d{2}-\\d{2})").matcher(normalizedMsg);
        if (m2.find()) {
            linkDate = LocalDate.parse(m2.group(1));
        }
        Optional<Doctor> doctorOpt = doctorService.findByContainedName(userMessage);
        if (doctorOpt.isPresent()) {
            Doctor doctor = doctorOpt.get();
            String reservationUrl = String.format(
                    "/reservation?dept=%s&doctorId=%d&doctorName=%s&doctorImage=%s",
                    doctor.getDepartment().getName(), doctor.getId(), doctor.getName(), doctor.getProfileImage()
            );
            if (linkDate != null) {
                reservationUrl += "&date=" + linkDate.toString();
            }
            Map<String, Object> response = Map.of(
                    "template", Map.of(
                            "outputs", List.of(
                                    Map.of("simpleText", Map.of(
                                            "text", String.format(
                                                    "%s 선생님 예약 페이지입니다.\n👉 <a href='%s'>예약하러 가기</a>",
                                                    doctor.getName(), reservationUrl
                                            )
                                    ))
                            )
                    )
            );
            return ResponseEntity.ok(response);
        }

        // 4. 진료과 안내 키워드 → 전체 진료과 리스트 출력
        if (userMessage.contains("진료과")) {
            // ngrok 외부 URL 주소값
            String baseUrl = "http://localhost/images/chatbot.png";

            List<Department> departments = departmentService.findAll();
            List<Map<String, Object>> cardItems = new ArrayList<>();

            for (Department dept : departments) {
                Map<String, Object> card = Map.of(
                        "title", "🏥 " + dept.getName(),
                        "thumbnail", Map.of(
                                "imageUrl", baseUrl // ✅ 외부에서 접근 가능한 URL
                        ),
                        "buttons", List.of(
                                Map.of(
                                        "action", "message",
                                        "label", "▶ " + dept.getName() + " 보기",
                                        "messageText", dept.getName()
                                )
                        )
                );
                cardItems.add(card);
            }

            Map<String, Object> response = Map.of(
                    "version", "2.0",
                    "template", Map.of(
                            "outputs", List.of(
                                    Map.of("carousel", Map.of(
                                            "type", "basicCard",
                                            "items", cardItems
                                    ))
                            )
                    )
            );

            return ResponseEntity.ok(response);
        }


        // 5. 특정 진료과 입력 → 해당 의사 목록 출력
        List<Department> allDepartments = departmentService.findAll();
        boolean matchedDepartment = false;

        for (Department dept : allDepartments) {
            if (userMessage.contains(dept.getName())) {
                matchedDepartment = true;

                List<Doctor> doctors = doctorService.findByDepartment(dept);
                if (doctors == null || doctors.isEmpty()) {
                    Map<String, Object> noDoctorResponse = Map.of(
                            "version", "2.0",
                            "template", Map.of(
                                    "outputs", List.of(
                                            Map.of("simpleText", Map.of(
                                                    "text", "현재 " + dept.getName() + " 진료과에는 등록된 의사가 없습니다."
                                            ))
                                    )
                            )
                    );
                    return ResponseEntity.ok(noDoctorResponse);
                }

                List<Map<String, Object>> cardItems = new ArrayList<>();

                for (Doctor doctor : doctors) {
                    String name = doctor.getName();
                    String profileImage = doctor.getProfileImage() != null && !doctor.getProfileImage().isBlank()
                            ? doctor.getProfileImage()
                            : "https://via.placeholder.com/80x80?text=의사";

                    Map<String, Object> doctorCard = Map.of(
                            "title", name + " 선생님",
                            "name", name,
                            "dept", dept.getName(),
                            "description", "", // 필요시 설명 추가
                            "thumbnail", Map.of("imageUrl", profileImage),
                            "buttons", List.of(
                                    Map.of(
                                            "action", "message",
                                            "label", "⏰ 진료표",
                                            "messageText", name + " 선생님 진료표"
                                    ),
                                    Map.of(
                                            "action", "message",
                                            "label", "📅 예약하기",
                                            "messageText", name + " 선생님"
                                    )
                            )
                    );
                    cardItems.add(doctorCard);
                }

                // ✅ carousel 응답 생성
                Map<String, Object> response = Map.of(
                        "version", "2.0",
                        "template", Map.of(
                                "outputs", List.of(
                                        Map.of("carousel", Map.of(
                                                "type", "basicCard",
                                                "items", cardItems
                                        ))
                                )
                        )
                );

                return ResponseEntity.ok(response);
            }
        }

// ✅ 매칭된 진료과가 없으면 안내
        if (!matchedDepartment && userMessage.matches(".*과.*")) {
            Map<String, Object> noDeptResponse = Map.of(
                    "version", "2.0",
                    "template", Map.of(
                            "outputs", List.of(
                                    Map.of("simpleText", Map.of(
                                            "text", "입력하신 진료과를 찾을 수 없습니다.\n정확한 진료과명을 다시 입력해 주세요."
                                    ))
                            )
                    )
            );
            return ResponseEntity.ok(noDeptResponse);
        }


        // 6. 의사 목록 전체 보기
        if (userMessage.contains("의사 목록")) {
            List<Doctor> doctors = doctorService.findAll();
            Map<Long, List<Schedule>> scheduleMap = scheduleService.getAllGroupedByDoctor();
            List<Map<String, Object>> cardItems = new ArrayList<>();

            // 버튼 label 길이 고정 함수 (한글 8자 기준)
            java.util.function.Function<String, String> padLabel = (label) -> {
                int targetLen = 8; // 원하는 글자 수
                if (label == null) label = "";
                int len = label.length();
                if (len >= targetLen) return label;
                StringBuilder sb = new StringBuilder(label);
                for (int i = len; i < targetLen; i++) sb.append(" ");
                return sb.toString();
            };

            for (Doctor doctor : doctors) {
                String name = doctor.getName();
                String deptName = doctor.getDepartment().getName();
                Map<String, Object> card = Map.of(
                        "title", name + " 선생님 (" + deptName + ")",
                        "dept", deptName, // ← 이 줄 추가!
                        "description", "", // 예약 가능 시간 텍스트 제거
                        "thumbnail", Map.of(
                                "imageUrl", doctor.getProfileImage() != null && !doctor.getProfileImage().isBlank()
                                        ? doctor.getProfileImage()
                                        : "https://via.placeholder.com/80x80?text=의사"
                        ),
                        "buttons", List.of(
                                Map.of(
                                        "action", "message",
                                        "label", padLabel.apply("⏰진료표"),
                                        "messageText", name + " 선생님 진료표"
                                ),
                                Map.of(
                                        "action", "message",
                                        "label", padLabel.apply("📅예약하기"),
                                        "messageText", name + " 선생님"
                                )
                        )
                );
                cardItems.add(card);
            }
            Map<String, Object> response = Map.of(
                    "template", Map.of(
                            "outputs", List.of(
                                    Map.of("carousel", Map.of(
                                            "type", "basicCard",
                                            "items", cardItems
                                    ))
                            )
                    )
            );
            return ResponseEntity.ok(response);
        }

        // 7. 그 외는 GPT 응답
        String gptReply = callGPT(userMessage);
        Map<String, Object> gptResponse = Map.of(
                "template", Map.of(
                        "outputs", List.of(
                                Map.of("simpleText", Map.of("text", gptReply))
                        )
                )
        );
        return ResponseEntity.ok(gptResponse);
    }

    private String extractUserMessage(Map<String, Object> request) {
        try {
            Map<String, Object> action = (Map<String, Object>) request.get("action");
            Map<String, Object> params = (Map<String, Object>) action.get("params");
            return (String) params.get("value");
        } catch (Exception e) {
            return "";
        }
    }

    private String callGPT(String message) {
        List<Department> departments = departmentService.findAll();
        List<Doctor> doctors = doctorService.findAll();
        Map<Long, List<Schedule>> doctorSchedules = scheduleService.getAllGroupedByDoctor();
        StringBuilder systemPrompt = new StringBuilder("너는 병원 상담 AI야. 아래 정보를 기반으로만 응답해.\n");
        for (Department dept : departments) {
            systemPrompt.append("진료과: ").append(dept.getName()).append("\n");
            for (Doctor doc : doctors.stream().filter(d -> d.getDepartment().getId().equals(dept.getId())).toList()) {
                systemPrompt.append("- ").append(doc.getName()).append(" 선생님 (")
                        .append(dept.getName()).append(")\n");
                List<Schedule> schedules = doctorSchedules.get(doc.getId());
                if (schedules != null) {
                    for (Schedule sched : schedules) {
                        systemPrompt.append("  > ")
                                .append(sched.getDayOfWeek()).append(": ")
                                .append(sched.getStartTime()).append(" ~ ")
                                .append(sched.getEndTime()).append("\n");
                    }
                }
            }
        }
        WebClient client = WebClient.builder()
                .baseUrl("https://openrouter.ai/api/v1/chat/completions")
                .defaultHeader("Authorization", "Bearer " + openaiApiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
        String requestBody = """
                {
                  "model": "mistralai/mistral-7b-instruct",
                  "messages": [
                    {"role": "system", "content": "%s"},
                    {"role": "user", "content": "%s"}
                  ]
                }
                """.formatted(systemPrompt.toString(), message);
        try {
            String response = client.post()
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            JsonNode jsonNode = objectMapper.readTree(response);
            return jsonNode.path("choices").get(0).path("message").path("content").asText();
        } catch (WebClientResponseException e) {
            return "OpenRouter 응답 에러: " + e.getStatusCode() + " - " + e.getResponseBodyAsString();
        } catch (Exception e) {
            return "OpenRouter 호출 실패: " + e.getMessage();
        }
    }
}