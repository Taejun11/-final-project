package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.dto.PharmacyDto;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class PharmacyService {

    private final String serviceKey = "BNhJYZ1IxvzrKVpxAp6%2FapHmG3GR6nHL8n7efvm9vfFDn5CdKof8Q%2FRhTeSDfwN3dqSDea%2BslWlqSplmM%2FZ4vw%3D%3D";

    public List<PharmacyDto> fetchFromOpenApi() {
        try {
            StringBuilder urlBuilder = new StringBuilder("https://apis.data.go.kr/B551182/pharmacyInfoService/getParmacyFullDown");
            urlBuilder.append("?serviceKey=").append(serviceKey);
            urlBuilder.append("&Q0=서울");
            urlBuilder.append("&Q1=구로구");
            urlBuilder.append("&numOfRows=100");
            urlBuilder.append("&pageNo=1");
            urlBuilder.append("&_type=json");

            URL url = new URL(urlBuilder.toString());
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            BufferedReader rd = new BufferedReader(new InputStreamReader(
                    conn.getResponseCode() >= 200 && conn.getResponseCode() <= 300
                            ? conn.getInputStream() : conn.getErrorStream(), "UTF-8"));

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = rd.readLine()) != null) {
                sb.append(line);
            }
            rd.close();
            conn.disconnect();

            JSONObject json = new JSONObject(sb.toString());
            JSONObject response = json.getJSONObject("response");
            JSONObject body = response.getJSONObject("body");
            JSONArray items = body.getJSONArray("items");

            List<PharmacyDto> list = new ArrayList<>();
            for (int i = 0; i < items.length(); i++) {
                JSONObject obj = items.getJSONObject(i);
                if (!obj.has("wgs84Lon") || !obj.has("wgs84Lat")) continue;

                PharmacyDto dto = new PharmacyDto();
                dto.setName(obj.optString("yadmNm"));
                dto.setAddress(obj.optString("addr"));
                dto.setTel(obj.optString("telno"));
                dto.setXPos(obj.optDouble("wgs84Lon"));
                dto.setYPos(obj.optDouble("wgs84Lat"));
                list.add(dto);
            }

            System.out.println("📦 응답 원문:\n" + sb.toString());


            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}
