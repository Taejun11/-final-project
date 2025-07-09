package THE_JEONG.Hospital.controller;

import THE_JEONG.Hospital.dto.PharmacyDto;
import THE_JEONG.Hospital.service.PharmacyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.util.List;

@Controller
public class PharmacyController {

    private final PharmacyService pharmacyService;

    public PharmacyController(PharmacyService pharmacyService) {
        this.pharmacyService = pharmacyService;
    }

    @GetMapping("/guide/pharmacy_map")
    public String pharmacyMap(Model model) throws IOException {
        List<PharmacyDto> pharmacies = pharmacyService.fetchFromOpenApi();
        ObjectMapper mapper = new ObjectMapper();
        String pharmaciesJson = mapper.writeValueAsString(pharmacies);  // ✅ JSON 문자열로 변환
        model.addAttribute("pharmaciesJson", pharmaciesJson);           // ✅ model에 등록
        return "guide/pharmacy_map";                                    // ✅ 템플릿 이름
    }

}
