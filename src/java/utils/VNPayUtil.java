// Tien ich ky / kiem tra chu ky VNPay (HMAC-SHA512).
// Cach VNPay ky: sap xep tham so theo ten (alphabet), ghep
// "ten=gia-tri-ma-hoa-URL" noi bang "&", roi ky HMAC-SHA512 bang HASH_SECRET.
// Chu ky nay chung minh du lieu khong bi sua tren duong truyen
// (neu ai doi so tien hay ma don thi chu ky se khong khop nua).
package utils;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.TreeMap;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class VNPayUtil {

    // Ky HMAC-SHA512, tra ve chuoi hex chu thuong.
    public static String hmacSHA512(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            SecretKeySpec key = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            mac.init(key);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            // HmacSHA512 luon co san trong JDK nen khong xay ra thuc te.
            throw new RuntimeException("Khong ky duoc HMAC-SHA512", e);
        }
    }

    // Ghep tham so thanh chuoi "k1=v1&k2=v2" de ky: sap xep theo ten,
    // bo value null / rong, value ma hoa URL (UTF-8).
    private static String ghepChuoiKy(Map<String, String> thamSo) {
        Map<String, String> sapXep = new TreeMap<>(thamSo);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : sapXep.entrySet()) {
            String value = e.getValue();
            if (value == null || value.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append('&');
            }
            sb.append(e.getKey()).append('=')
              .append(URLEncoder.encode(value, StandardCharsets.UTF_8));
        }
        return sb.toString();
    }

    // Tao URL thanh toan: ghep chuoi ky, ky HMAC-SHA512, gan them
    // vnp_SecureHash vao cuoi URL roi tra ve de servlet redirect sang VNPay.
    public static String taoUrlThanhToan(Map<String, String> thamSo,
                                         String secret, String payUrl) {
        String chuoiKy = ghepChuoiKy(thamSo);
        String chuKy = hmacSHA512(secret, chuoiKy);
        return payUrl + "?" + chuoiKy + "&vnp_SecureHash=" + chuKy;
    }

    // Kiem tra chu ky VNPay tra ve: bo vnp_SecureHash va vnp_SecureHashType
    // ra khoi bang tham so, ky lai roi so sanh voi chu ky nhan duoc.
    // VNPay tra chu ky dang hex CHU HOA nen so sanh khong phan biet hoa/thuong.
    public static boolean kiemTraChuKy(Map<String, String> thamSo, String secret) {
        String chuKyNhan = thamSo.get("vnp_SecureHash");
        if (chuKyNhan == null || chuKyNhan.isEmpty()) {
            return false;
        }
        Map<String, String> banSao = new TreeMap<>(thamSo);
        banSao.remove("vnp_SecureHash");
        banSao.remove("vnp_SecureHashType");
        String chuKyTinh = hmacSHA512(secret, ghepChuoiKy(banSao));
        return chuKyTinh.equalsIgnoreCase(chuKyNhan);
    }

    // Duong dan goc cua app: "http://host:port/contextPath".
    // Dung de tao Return URL / IPN URL, chay dung ca localhost:8085
    // lan ngrok (lay tu request that nen khong can ghi cung host).
    public static String layDuongDanGoc(HttpServletRequest request) {
        String url = request.getRequestURL().toString();
        String ctx = request.getContextPath();
        if (ctx == null || ctx.isEmpty()) {
            // App chay o goc (context ""): cat phan servlet path o cuoi.
            return url.substring(0, url.lastIndexOf('/'));
        }
        int i = url.indexOf(ctx);
        return i >= 0 ? url.substring(0, i + ctx.length()) : url;
    }
}
