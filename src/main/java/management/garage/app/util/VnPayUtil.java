package management.garage.app.util;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public final class VnPayUtil {
    private VnPayUtil(){}
    public static String hmacSHA512(String key, String data) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA512");
            hmac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] bytes = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }
    public static String hashAllFields(Map<String, String> fields, String hashSecret) {
        // clone & bỏ rỗng + bỏ vnp_SecureHash/vnp_SecureHashType
        Map<String, String> toSign = new HashMap<>();
        fields.forEach((k,v)->{
            if (v != null && !v.isEmpty()
                    && !k.equalsIgnoreCase("vnp_SecureHash")
                    && !k.equalsIgnoreCase("vnp_SecureHashType")) {
                toSign.put(k, v);
            }
        });
        // sort & build query đúng như sample VNPAY
        List<String> fieldNames = new ArrayList<>(toSign.keySet());
        Collections.sort(fieldNames);
        StringBuilder sb = new StringBuilder();
        for (int i=0; i<fieldNames.size(); i++) {
            String key = fieldNames.get(i);
            String value = toSign.get(key);
            sb.append(URLEncoder.encode(key, StandardCharsets.UTF_8))
                    .append("=")
                    .append(URLEncoder.encode(value, StandardCharsets.UTF_8));
            if (i < fieldNames.size()-1) sb.append("&");
        }
        return hmacSHA512(hashSecret, sb.toString());
    }

    public static String buildQuery(Map<String, String> params) {
        return params.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> urlEncode(e.getKey()) + "=" + urlEncode(e.getValue()))
                .collect(Collectors.joining("&"));
    }
    public static String urlEncode(String s){
        try { return URLEncoder.encode(s, StandardCharsets.UTF_8)
                .replace("+","%20"); } catch (Exception e){ throw new RuntimeException(e); }
    }
}
