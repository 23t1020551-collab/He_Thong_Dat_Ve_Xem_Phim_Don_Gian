// Tao URL anh ma VietQR de khach quet chuyen khoan.
// Dung API cong khai img.vietqr.io (khong can dang ky, khong can key):
// anh QR ma hoa san ngan hang + so tai khoan + so tien + noi dung.
// Khach quet bang app ngan hang la chuyen dung so tien, dung noi dung.
package utils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class VietQrUtil {

    // Tra ve URL anh QR (dang .../compact2.png). soTien lam tron ve so nguyen
    // vi VietQR chi nhan so tien VND nguyen. noiDung nen viet khong dau,
    // khong khoang trang (vi du "DATVE12").
    public static String taoUrlQr(double soTien, String noiDung) {
        long amount = Math.round(soTien);
        String addInfo = URLEncoder.encode(noiDung, StandardCharsets.UTF_8);
        String accountName =
                URLEncoder.encode(ThanhToanConfig.TEN_TAI_KHOAN, StandardCharsets.UTF_8);
        return "https://img.vietqr.io/image/"
                + ThanhToanConfig.BANK_BIN + "-"
                + ThanhToanConfig.SO_TAI_KHOAN + "-compact2.png"
                + "?amount=" + amount
                + "&addInfo=" + addInfo
                + "&accountName=" + accountName;
    }
}
