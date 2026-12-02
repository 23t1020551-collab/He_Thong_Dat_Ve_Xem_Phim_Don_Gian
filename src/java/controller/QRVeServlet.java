// Servlet tra anh QR cua 1 ve (ma QR luu o ve.ma_ve_qr).
// URL: /qr-ve?maVe=... — YEU CAU DANG NHAP (filter KHONG cho qua tu do).
// Khach chi lay duoc QR ve cua minh; ADMIN lay duoc moi ve.
// Tra ve anh PNG; khong co ve hoac ve chua co ma QR -> 404.
package controller;

import dao.VeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.TaiKhoan;
import model.Ve;
import utils.AuthHelper;
import utils.BanQuayHelper;
import utils.QRCodeUtil;

@WebServlet("/qr-ve")
public class QRVeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int maVe = parseInt(request.getParameter("maVe"), 0);
        Ve ve = null;
        if (maVe > 0) {
            if (AuthHelper.isAdmin(session)) {
                ve = VeDAO.getVeChiTietByIdAdmin(maVe);
            } else {
                ve = VeDAO.getVeChiTietById(maVe, user.getMaTaiKhoan());
                // Nhan vien in ve ban tai quay: ve cua Khach vang lai.
                // (Khong co cho nay thi anh QR tren trang thanh cong / ve in
                // ra se 404 vi ve khong dung ten tai khoan nhan vien.)
                if (ve == null && AuthHelper.isNhanVien(session)) {
                    int maKhachVangLai = BanQuayHelper.layMaTaiKhoanKhachVangLai();
                    if (maKhachVangLai > 0) {
                        ve = VeDAO.getVeChiTietById(maVe, maKhachVangLai);
                    }
                }
            }
        }

        if (ve == null || ve.getMaVeQr() == null || ve.getMaVeQr().trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            byte[] png = QRCodeUtil.toPng(ve.getMaVeQr());
            response.setContentType("image/png");
            response.setContentLength(png.length);
            response.getOutputStream().write(png);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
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
}
