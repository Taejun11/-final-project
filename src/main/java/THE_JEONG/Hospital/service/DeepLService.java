package THE_JEONG.Hospital.service;

import org.springframework.stereotype.Service;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

@Service
public class DeepLService {

    private final String apiKey = "65091472-45d3-4558-b6a6-49ee8c37aaa7:fx";
    private final String apiURL = "https://api-free.deepl.com/v2/translate";

    /**
     * ✅ 범용 번역 메서드 (sourceLang 생략 가능 → 자동 감지)
     */
    public String translate(String text, String sourceLang, String targetLang) {
        if (text == null || text.isBlank()) {
            return ""; // 빈 문자열이면 그냥 반환
        }

        try {
            // ✅ source_lang은 optional → null이면 자동 감지
            StringBuilder params = new StringBuilder();
            params.append("auth_key=").append(apiKey);
            params.append("&text=").append(URLEncoder.encode(text, StandardCharsets.UTF_8));
            if (sourceLang != null && !sourceLang.isBlank()) {
                params.append("&source_lang=").append(sourceLang.toUpperCase());
            }
            params.append("&target_lang=").append(targetLang.toUpperCase());

            URL url = new URL(apiURL + "?" + params);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            con.setDoOutput(true);

            int responseCode = con.getResponseCode();

            BufferedReader br = new BufferedReader(new InputStreamReader(
                    responseCode == 200 ? con.getInputStream() : con.getErrorStream(),
                    StandardCharsets.UTF_8));

            StringBuilder response = new StringBuilder();
            String inputLine;
            while ((inputLine = br.readLine()) != null) {
                response.append(inputLine);
            }
            br.close();

            if (responseCode != 200) {
                System.err.println("DeepL API Error: " + response);
                return null;
            }

            JSONObject json = new JSONObject(response.toString());
            return json
                    .getJSONArray("translations")
                    .getJSONObject(0)
                    .getString("text");

        } catch (Exception e) {
            e.printStackTrace();
            return null; // 실패 시 null 반환
        }
    }

    /**
     * ✅ 한글 → 영어 전용 (sourceLang 생략 → 자동 감지)
     */
    public String translateToEnglish(String koreanText) {
        return translate(koreanText, "KO", "EN");
    }

    /**
     * ✅ 영어 → 한글 전용
     */
    public String translateToKorean(String englishText) {
        return translate(englishText, "EN", "KO");
    }

    /**
     * ✅ 언어 자동 감지 후 영어 번역 (source_lang 생략)
     */
    public String autoDetectToEnglish(String text) {
        return translate(text, null, "EN");
    }
}
