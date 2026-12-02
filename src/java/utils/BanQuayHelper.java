// Helper cho ban ve tai quay (nhan vien ban cho khach vang lai).
// Khi nhan vien ban ve tai quay (session co co "banVeQuay"), moi thao tac
// giu ghe / dat ve dung tai khoan "Khach vang lai" thay vi tai khoan nhan
// vien, de don ban tai quay ghi vao tai khoan khach vang lai (khach mua
// tai quay khong co tai khoan rieng). Khong co co thi dung tai khoan
// dang dang nhap nhu binh thuong.
package utils;

import dao.TaiKhoanDAO;
import jakarta.servlet.http.HttpSession;
import model.TaiKhoan;

public class BanQuayHelper {

    public static final String EMAIL_KHACH_VANG_LAI = "khach-vang-lai@cinema.local";

    // Co dang ban ve tai quay khong.
    public static boolean dangBanQuay(HttpSession session) {
        return session != null
                && Boolean.TRUE.equals(session.getAttribute("banVeQuay"));
    }

    // Ma tai khoan Khach vang lai (0 neu chua tao — chay TAO-NHAN-VIEN.sql).
    public static int layMaTaiKhoanKhachVangLai() {
        TaiKhoan khachVangLai = TaiKhoanDAO.getByEmail(EMAIL_KHACH_VANG_LAI);
        return khachVangLai == null ? 0 : khachVangLai.getMaTaiKhoan();
    }

    // Ma tai khoan hieu luc cho luong dat ve hien tai: ban quay thi dung
    // tai khoan Khach vang lai; neu chua tao tai khoan do thi tam dung
    // tai khoan nhan vien (CheckoutServlet se bao loi ro rang truoc khi
    // tao don, de nhan vien biet phai chay file TAO-NHAN-VIEN.sql).
    public static int layMaTaiKhoan(HttpSession session) {
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            return 0;
        }
        if (dangBanQuay(session)) {
            int maKhachVangLai = layMaTaiKhoanKhachVangLai();
            if (maKhachVangLai > 0) {
                return maKhachVangLai;
            }
        }
        return user.getMaTaiKhoan();
    }

    // Don nay co phai don ban tai quay khong (don cua tai khoan Khach vang lai,
    // do nhan vien ban). Dung de hien nut xac nhan / in ve cho nhan vien.
    public static boolean laDonBanQuay(HttpSession session, int maTaiKhoanHoaDon) {
        if (!AuthHelper.isNhanVien(session)) {
            return false;
        }
        int maKhachVangLai = layMaTaiKhoanKhachVangLai();
        return maKhachVangLai > 0 && maKhachVangLai == maTaiKhoanHoaDon;
    }

    // Ai duoc xem 1 hoa don: chinh chu don, hoac nhan vien xem don ban tai quay
    // (don cua Khach vang lai). Nhan vien KHONG duoc xem don online cua khach.
    public static boolean coQuyenXemDon(HttpSession session, int maTaiKhoanHoaDon) {
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            return false;
        }
        if (maTaiKhoanHoaDon == user.getMaTaiKhoan()) {
            return true;
        }
        return laDonBanQuay(session, maTaiKhoanHoaDon);
    }
}
