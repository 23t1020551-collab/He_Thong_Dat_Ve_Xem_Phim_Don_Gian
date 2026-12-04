// Servlet thanh toan VNPay Sandbox (thanh toan TU DONG cho khach dat ONLINE).
// Ban tai quay KHONG di qua day (giu VietQR + nhan vien xac nhan nhu cu).
// 3 duong dan trong 1 servlet, phan biet bang getServletPath():
// - /vnpay-pay: tao URL thanh toan roi redirect khach sang trang VNPay.
// - /vnpay-return: VNPay tra khach ve day sau khi thanh toan xong
//   (Return URL — trinh duyet chuyen ve, du de xac nhan don khi demo local).
// - /vnpay-ipn: VNPay server goi thang vao day de bao ket qua (IPN).
//   Can cau hinh URL nay trong cong cu SIT cua VNPay; voi demo local thi
//   Return URL o tren da du xac nhan don.
// The test sandbox (khong tru tien that): ngan hang NCB,
// so 9704198526191432198, ten NGUYEN VAN A, ngay phat hanh 07/15, OTP 123456.
package controller;

import dao.HoaDonDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;
import model.HoaDon;
import model.TaiKhoan;
import utils.AuthHelper;
import utils.BanQuayHelper;
import utils.VNPayConfig;
import utils.VNPayUtil;

@WebServlet({"/vnpay-pay", "/vnpay-return", "/vnpay-ipn"})
public class VNPayServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/vnpay-pay".equals(path)) {
            taoThanhToan(request, response);
        } else if ("/vnpay-return".equals(path)) {
            xuLyReturn(request, response);
        } else if ("/vnpay-ipn".equals(path)) {
            xuLyIpn(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/movies");
        }
    }

    // /vnpay-pay: tao URL thanh toan VNPay cho 1 don CHO_THANH_TOAN roi redirect.
    private void taoThanhToan(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int maHoaDon = parseInt(request.getParameter("maHoaDon"), 0);
        HoaDon hoaDon = maHoaDon > 0 ? HoaDonDAO.getById(maHoaDon) : null;
        // Chi chu don (hoac nhan vien xem don ban quay) moi duoc thanh toan,
        // va don phai dang CHO_THANH_TOAN (don da thanh toan roi thi khong
        // tao link moi nua).
        if (hoaDon == null
                || !BanQuayHelper.coQuyenXemDon(session, hoaDon.getMaTaiKhoan())
                || !"CHO_THANH_TOAN".equals(hoaDon.getTrangThaiThanhToan())) {
            response.sendRedirect(request.getContextPath() + "/history");
            return;
        }

        // vnp_TxnRef phai duy nhat moi lan thu: ghep ma don + thoi gian hien tai
        // (khach bam "thu lai" thi co ma moi, VNPay khong bao trung don).
        // vnp_Amount tinh theo don vi xu: so tien VND x 100.
        Map<String, String> thamSo = new HashMap<>();
        thamSo.put("vnp_Version", VNPayConfig.VERSION);
        thamSo.put("vnp_Command", VNPayConfig.COMMAND);
        thamSo.put("vnp_TmnCode", VNPayConfig.TMN_CODE);
        thamSo.put("vnp_Amount",
                String.valueOf(Math.round(hoaDon.getTongTien() * 100)));
        thamSo.put("vnp_CurrCode", VNPayConfig.CURR_CODE);
        thamSo.put("vnp_TxnRef", maHoaDon + "_" + System.currentTimeMillis());
        thamSo.put("vnp_OrderInfo",
                "Thanh toan ve xem phim - Ma hoa don: " + maHoaDon);
        thamSo.put("vnp_OrderType", VNPayConfig.ORDER_TYPE);
        thamSo.put("vnp_Locale", VNPayConfig.LOCALE);
        thamSo.put("vnp_ReturnUrl",
                VNPayUtil.layDuongDanGoc(request) + "/vnpay-return");
        thamSo.put("vnp_IpAddr", request.getRemoteAddr());
        // Gio tao don dang yyyyMMddHHmmss, mui gio Viet Nam.
        // SimpleDateFormat KHONG thread-safe nen tao moi trong ham,
        // khong dung bien static dung chung.
        SimpleDateFormat dinhDang = new SimpleDateFormat("yyyyMMddHHmmss");
        dinhDang.setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        thamSo.put("vnp_CreateDate", dinhDang.format(new Date()));

        String url = VNPayUtil.taoUrlThanhToan(
                thamSo, VNPayConfig.HASH_SECRET, VNPayConfig.PAY_URL);
        response.sendRedirect(url);
    }

    // /vnpay-return: VNPay tra khach ve sau khi thanh toan.
    // Kiem tra chu ky truoc (du lieu chua xac thuc thi khong tin),
    // roi kiem tra ma ket qua + so tien, sau do xac nhan don.
    private void xuLyReturn(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Map<String, String> thamSo = layThamSoVnpay(request);
        int maHoaDon = parseMaHoaDon(thamSo.get("vnp_TxnRef"));
        HoaDon hoaDon = maHoaDon > 0 ? HoaDonDAO.getById(maHoaDon) : null;
        if (hoaDon == null) {
            response.sendRedirect(request.getContextPath() + "/history");
            return;
        }

        // Sai chu ky = du lieu co the bi sua: KHONG xac nhan don.
        if (!VNPayUtil.kiemTraChuKy(thamSo, VNPayConfig.HASH_SECRET)) {
            chuyenVeChoChuyenKhoan(request, response, maHoaDon,
                    "Chu ky khong hop le. Don chua duoc xac nhan, ban co the thu lai.");
            return;
        }

        // Thanh cong that chi khi ca 2 ma deu "00" VA so tien VNPay bao
        // dung bang tong tien don (chong sua so tien).
        boolean thanhCong = "00".equals(thamSo.get("vnp_ResponseCode"))
                && "00".equals(thamSo.get("vnp_TransactionStatus"))
                && parseLong(thamSo.get("vnp_Amount"), -1)
                        == Math.round(hoaDon.getTongTien() * 100);
        if (thanhCong) {
            // xacNhanThanhToan chi doi don CHO_THANH_TOAN; neu don da duoc
            // xac nhan truoc do (khach F5 / goi lai link) thi van ve trang
            // thanh cong, khong bao loi.
            HoaDonDAO.xacNhanThanhToan(maHoaDon);
            response.sendRedirect(request.getContextPath()
                    + "/thanh-cong?maHoaDon=" + maHoaDon);
        } else {
            chuyenVeChoChuyenKhoan(request, response, maHoaDon,
                    "Thanh toan chua thanh cong. Ban co the thu lai.");
        }
    }

    // /vnpay-ipn: VNPay server goi thang (khong qua trinh duyet khach).
    // Tra JSON theo quy dinh cua VNPay, VNPay se goi lai neu khong nhan
    // duoc RspCode "00".
    private void xuLyIpn(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, String> thamSo = layThamSoVnpay(request);
        int maHoaDon = parseMaHoaDon(thamSo.get("vnp_TxnRef"));
        HoaDon hoaDon = maHoaDon > 0 ? HoaDonDAO.getById(maHoaDon) : null;
        if (hoaDon == null) {
            traJson(response, "01", "Order not found");
            return;
        }
        if (!VNPayUtil.kiemTraChuKy(thamSo, VNPayConfig.HASH_SECRET)) {
            traJson(response, "97", "Invalid signature");
            return;
        }
        if (!"CHO_THANH_TOAN".equals(hoaDon.getTrangThaiThanhToan())) {
            traJson(response, "02", "Order already confirmed");
            return;
        }
        boolean thanhCong = "00".equals(thamSo.get("vnp_ResponseCode"))
                && "00".equals(thamSo.get("vnp_TransactionStatus"));
        long soTienVnpay = parseLong(thamSo.get("vnp_Amount"), -1);
        if (soTienVnpay != Math.round(hoaDon.getTongTien() * 100)) {
            traJson(response, "04", "Invalid amount");
            return;
        }
        if (thanhCong) {
            HoaDonDAO.xacNhanThanhToan(maHoaDon);
            traJson(response, "00", "Confirm Success");
        } else {
            // Giao dich that bai: khong xac nhan don, nhung van tra "00"
            // de VNPay biet da nhan thong bao (khong goi lai nua).
            traJson(response, "00", "Transaction failed");
        }
    }

    // Gom cac tham so VNPay tra ve (chi lay nhung param bat dau "vnp_").
    private Map<String, String> layThamSoVnpay(HttpServletRequest request) {
        Map<String, String> ketQua = new HashMap<>();
        for (Map.Entry<String, String[]> e : request.getParameterMap().entrySet()) {
            if (e.getKey().startsWith("vnp_") && e.getValue() != null
                    && e.getValue().length > 0) {
                ketQua.put(e.getKey(), e.getValue()[0]);
            }
        }
        return ketQua;
    }

    // vnp_TxnRef dang "maHoaDon_thoiGian": lay phan truoc dau "_" lam ma don.
    private int parseMaHoaDon(String txnRef) {
        if (txnRef == null || txnRef.isEmpty()) {
            return 0;
        }
        int i = txnRef.indexOf('_');
        return parseInt(i >= 0 ? txnRef.substring(0, i) : txnRef, 0);
    }

    // Ve trang cho chuyen khoan kem thong bao loi (don van CHO_THANH_TOAN
    // nen trang nay van hien ma VietQR de khach thu cach khac).
    private void chuyenVeChoChuyenKhoan(HttpServletRequest request,
            HttpServletResponse response, int maHoaDon, String thongBao)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/cho-chuyen-khoan"
                + "?maHoaDon=" + maHoaDon
                + "&loi=" + URLEncoder.encode(thongBao, StandardCharsets.UTF_8));
    }

    // Tra JSON don gian {"RspCode":"..","Message":".."} cho IPN.
    private void traJson(HttpServletResponse response, String rspCode,
                         String message) throws IOException {
        response.getWriter().write("{\"RspCode\":\"" + rspCode
                + "\",\"Message\":\"" + message + "\"}");
    }

    // Parse so nguyen, loi thi tra gia tri mac dinh (khong nem exception).
    private int parseInt(String s, int macDinh) {
        if (s == null || s.trim().isEmpty()) {
            return macDinh;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return macDinh;
        }
    }

    // Parse so long, loi thi tra gia tri mac dinh (khong nem exception).
    private long parseLong(String s, long macDinh) {
        if (s == null || s.trim().isEmpty()) {
            return macDinh;
        }
        try {
            return Long.parseLong(s.trim());
        } catch (NumberFormatException e) {
            return macDinh;
        }
    }
}
