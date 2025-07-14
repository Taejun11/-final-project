package THE_JEONG.Hospital.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.*;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import java.time.LocalDateTime;
import java.util.Locale;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // ✅ 정적 이미지 리소스 매핑
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/profile/**")
                .addResourceLocations("file:///C:/upload/profile/");

        //volunteer 파일 경로 추가
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:///C:/upload/volunteer/");

        //volunteer 파일 경로 추가
        registry.addResourceHandler("/notice/**")
                .addResourceLocations("classpath:/static/images/notice/");
    }
//    날짜 형식 지정
    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addFormatterForFieldType(LocalDateTime.class, new LocalDateTimeFormatter());
    }

}
