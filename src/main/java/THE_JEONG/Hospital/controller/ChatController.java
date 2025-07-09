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

        // 1. 의사명 포함된 경우 예약 링크 응답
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

        // 2. 그 외는 GPT 응답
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
