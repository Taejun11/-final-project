//package THE_JEONG.Hospital.controller;
//
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//
//@RestController
//@RequestMapping("/upload")
//public class ImageController {
//
//    @PostMapping("/image")
//    public String handleImageUpload(@RequestParam("file") MultipartFile file) throws IOException {
//        // 업로드 처리
//        return "/images/";
//    }
//
//    @PostMapping("/image")
//    @PreAuthorize("hasRole('A')") // 관리자만 업로드 가능
//    public String uploadImage(@RequestParam("file") MultipartFile file) { ... }
//
//}
//
