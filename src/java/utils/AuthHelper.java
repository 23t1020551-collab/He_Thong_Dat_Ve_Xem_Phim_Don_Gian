// Helper dung chung: moi servlet admin dung AuthHelper thay vi
// lap lai doan check session "user" + vaiTro ADMIN o moi file.
package utils;

import jakarta.servlet.http.HttpSession;

import model.TaiKhoan;

public class AuthHelper {

    // Lay user dang dang nhap tu session, null neu chua dang nhap.
    public static TaiKhoan getUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object o = session.getAttribute("user");
        return (o instanceof TaiKhoan) ? (TaiKhoan) o : null;
    }

    // Da dang nhap chua.
    public static boolean isLogin(HttpSession session) {
        return getUser(session) != null;
    }

    // Co phai ADMIN khong (dung cho moi servlet /admin/*).
    public static boolean isAdmin(HttpSession session) {
        TaiKhoan user = getUser(session);
        return user != null && "ADMIN".equalsIgnoreCase(user.getVaiTro());
    }

    // Co phai NHAN_VIEN khong (dung cho moi servlet /nhan-vien/*).
    // Nhan vien xac nhan chuyen khoan + ban ve tai quay bang tai khoan
    // cua minh, KHONG dung tai khoan admin.
    public static boolean isNhanVien(HttpSession session) {
        TaiKhoan user = getUser(session);
        return user != null && "NHAN_VIEN".equalsIgnoreCase(user.getVaiTro());
    }
}
