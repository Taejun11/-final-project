package THE_JEONG.Hospital.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class ImageController {

    private String uploadDir;

    @PostMapping("/image")
    @PreAuthorize("hasRole('A')") // 관리자만 업로드 가능
    public String handleImageUpload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("파일이 비어 있습니다.");
        }

        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs(); // 디렉토리 없으면 생성

        String originalFilename = file.getOriginalFilename();
        String storedFilename = UUID.randomUUID() + "_" + originalFilename;
        File dest = new File(dir, storedFilename);
        file.transferTo(dest);

        return "/images/notice/" + storedFilename;
    }
}
