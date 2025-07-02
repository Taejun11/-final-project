package THE_JEONG.Hospital.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;

    public void sendPasswordResetEmail(String to, String tempPassword) {
        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, false, "UTF-8");

            helper.setTo(to);
            helper.setSubject("[병원 예약 시스템] 임시 비밀번호 안내");

            String html = """
                <div style="font-family: Arial, sans-serif; padding: 20px; background-color: #f9f9f9;">
                    <h2 style="color: #333;">임시 비밀번호 안내</h2>
                    <p>안녕하세요.</p>
                    <p>요청하신 <strong>임시 비밀번호</strong>는 아래와 같습니다:</p>
                    <div style="padding: 10px 20px; background-color: #eee; border-radius: 6px; display: inline-block; font-size: 18px; font-weight: bold; margin: 15px 0;">
                        %s
                    </div>
                    <p>로그인 후 <strong>반드시 비밀번호를 변경</strong>해주세요.</p>
                    <p style="margin-top: 30px;">
                        <a href="http://localhost/login" style="
                            background-color: #007bff;
                            color: white;
                            padding: 10px 20px;
                            text-decoration: none;
                            border-radius: 5px;
                            display: inline-block;
                            font-weight: bold;
                        ">로그인 페이지로 이동</a>
                    </p>
                    <hr style="margin-top:30px;">
                    <p style="font-size: 12px; color: #888;">본 메일은 자동으로 발송되었습니다.</p>
                </div>
            """.formatted(tempPassword);

            helper.setText(html, true); // 두 번째 인자 true: HTML 사용
            javaMailSender.send(mimeMessage);

        } catch (MessagingException e) {
            throw new RuntimeException("이메일 발송 실패: " + e.getMessage());
        }
    }
}