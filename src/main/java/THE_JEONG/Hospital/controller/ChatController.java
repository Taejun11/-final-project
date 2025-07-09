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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ChatController {

    @Value("${openai.api.key}")
    private String openaiApiKey;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DepartmentService departmentService;
    private final DoctorService doctorService;
    private final ScheduleService scheduleService;

    @PostMapping(value = "/chat")
    public Object handleChat(@RequestBody Map<String, Object> body) {
        try {
            Map<String, Object> action = (Map<String, Object>) body.get("action");
            Map<String, Object> params = (Map<String, Object>) action.get("params");
            String message = (String) params.get("value");

            if (message == null || message.isBlank()) {
                throw new IllegalArgumentException("입력값이 비어 있습니다.");
            }

            String gptResponse = callGPT(message);

            Map<String, Object> simpleText = Map.of(
                    "simpleText", Map.of("text", gptResponse)
            );

            return Map.of(
                    "version", "2.0",
                    "template", Map.of("outputs", List.of(simpleText))
            );
        } catch (Exception e) {
            return Map.of(
                    "version", "2.0",
                    "template", Map.of("outputs", List.of(
                            Map.of("simpleText", Map.of("text", "에러 발생: " + e.getMessage()))
                    ))
            );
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
