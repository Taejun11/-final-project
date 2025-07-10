package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.entity.Department;
import THE_JEONG.Hospital.entity.Doctor;
import THE_JEONG.Hospital.entity.Schedule;
import THE_JEONG.Hospital.service.DepartmentService;
import THE_JEONG.Hospital.service.DoctorService;
import THE_JEONG.Hospital.service.ScheduleService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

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

    @PostMapping("/chat")
    public ResponseEntity<?> chatWithGPT(@RequestBody Map<String, Object> request) {
        String userMessage = extractUserMessage(request);

        // 1. 특정 의사 이름 포함 → 예약 링크 응답
        Optional<Doctor> doctorOpt = doctorService.findByContainedName(userMessage);
        if (doctorOpt.isPresent()) {
            Doctor doctor = doctorOpt.get();
            String reservationUrl = String.format(
                    "/reservation?dept=%s&doctorId=%d&doctorName=%s&doctorImage=%s",
                    doctor.getDepartment().getName(), doctor.getId(), doctor.getName(), doctor.getProfileImage()
            );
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

        // 2. 진료과 안내 키워드 → 전체 진료과 리스트 출력
        if (userMessage.contains("진료과")) {
            List<Department> departments = departmentService.findAll();
            List<Map<String, Object>> cardItems = new ArrayList<>();

            for (Department dept : departments) {
                Map<String, Object> card = Map.of(
                        "title", "🏥 " + dept.getName(),
                        "description", "의사 목록 보기",
                        "thumbnail", Map.of(
                                "imageUrl", "https://cdn-icons-png.flaticon.com/512/3209/3209265.png"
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

        // 3. 특정 진료과 입력 → 해당 의사 목록 출력
        List<Department> allDepartments = departmentService.findAll();
        boolean matchedDepartment = false;
        for (Department dept : allDepartments) {
            if (userMessage.contains(dept.getName())) {
                matchedDepartment = true;
                List<Doctor> doctors = doctorService.findByDepartment(dept);

                if (doctors == null || doctors.isEmpty()) {
                    Map<String, Object> noDoctorResponse = Map.of(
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

                Map<Long, List<Schedule>> scheduleMap = scheduleService.getAllGroupedByDoctor();
                List<Map<String, Object>> cardItems = new ArrayList<>();

                for (Doctor doctor : doctors) {
                    String name = doctor.getName();
                    StringBuilder description = new StringBuilder();

                    List<Schedule> schedules = scheduleMap.get(doctor.getId());
                    if (schedules != null && !schedules.isEmpty()) {
                        description.append("예약 가능 시간:\n");
                        for (Schedule sched : schedules) {
                            description.append("• ")
                                    .append(sched.getDayOfWeek()).append(" ")
                                    .append(sched.getStartTime()).append(" ~ ")
                                    .append(sched.getEndTime()).append("\n");
                        }
                    } else {
                        description.append("예약 정보가 없습니다.");
                    }

                    Map<String, Object> card = Map.of(
                            "title", name + " 선생님 (" + dept.getName() + ")",
                            "description", description.toString().trim(),
                            "thumbnail", Map.of(
                                    "imageUrl", doctor.getProfileImage() != null && !doctor.getProfileImage().isBlank()
                                            ? doctor.getProfileImage()
                                            : "https://via.placeholder.com/80x80?text=의사"
                            ),
                            "buttons", List.of(
                                    Map.of(
                                            "action", "message",
                                            "label", "예약하기",
                                            "messageText", name + " 선생님 예약하고 싶어요"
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
        }

        if (!matchedDepartment && userMessage.matches(".*과.*")) {
            Map<String, Object> noDeptResponse = Map.of(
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

        // 4. 의사 목록 전체 보기
        if (userMessage.contains("추천") || userMessage.contains("의사 목록")) {
            List<Doctor> doctors = doctorService.findAll();
            Map<Long, List<Schedule>> scheduleMap = scheduleService.getAllGroupedByDoctor();
            List<Map<String, Object>> cardItems = new ArrayList<>();

            for (Doctor doctor : doctors) {
                String name = doctor.getName();
                String deptName = doctor.getDepartment().getName();
                StringBuilder description = new StringBuilder();

                List<Schedule> schedules = scheduleMap.get(doctor.getId());
                if (schedules != null && !schedules.isEmpty()) {
                    description.append("예약 가능 시간:\n");
                    for (Schedule sched : schedules) {
                        description.append("• ")
                                .append(sched.getDayOfWeek()).append(" ")
                                .append(sched.getStartTime()).append(" ~ ")
                                .append(sched.getEndTime()).append("\n");
                    }
                } else {
                    description.append("예약 정보가 없습니다.");
                }

                Map<String, Object> card = Map.of(
                        "title", name + " 선생님 (" + deptName + ")",
                        "description", description.toString().trim(),
                        "thumbnail", Map.of(
                                "imageUrl", doctor.getProfileImage() != null && !doctor.getProfileImage().isBlank()
                                        ? doctor.getProfileImage()
                                        : "https://via.placeholder.com/80x80?text=의사"
                        ),
                        "buttons", List.of(
                                Map.of(
                                        "action", "message",
                                        "label", "예약하기",
                                        "messageText", name + " 선생님 예약하고 싶어요"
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

        // 5. 그 외는 GPT 응답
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
