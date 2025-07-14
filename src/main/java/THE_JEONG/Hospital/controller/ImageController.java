package THE_JEONG.Hospital.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class ImageController {

    private static final String uploadDir = "C:/upload/notice/";

    @PostMapping("/image")
    @PreAuthorize("hasRole('A')") // 관리자만 업로드 가능
    public Map<String, Object> uploadImage(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 디렉토리 없으면 생성
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            // 저장할 파일명
            String storedFilename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            File dest = new File(dir, storedFilename);
            file.transferTo(dest);

            // TinyMCE는 location 키를 찾음
            response.put("location", "/files/notice/" + storedFilename);
        } catch (IOException e) {
            response.put("error", "Image upload failed: " + e.getMessage());
        }
        return response;
    }
}
