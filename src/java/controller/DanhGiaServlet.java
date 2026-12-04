// Servlet nhan danh gia phim.
// URL: /danh-gia — chi doPost, YEU CAU DANG NHAP.
// 1 tai khoan danh gia 1 phim toi da 1 lan: danh gia lai thi cap nhat
// ban cu (xem DanhGiaDAO.themHoacCapNhat).
package controller;

import dao.DanhGiaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.TaiKhoan;
import utils.AuthHelper;

@WebServlet("/danh-gia")
public class DanhGiaServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int maPhim = parseInt(request.getParameter("maPhim"), 0);
        if (maPhim <= 0) {
            response.sendRedirect(request.getContextPath() + "/movies");
            return;
        }

        // So sao chi nhan 1..5, noi dung bat buoc, cat toi da 500 ky tu.
        int soSao = parseInt(request.getParameter("soSao"), 0);
        String noiDung = request.getParameter("noiDung");
        noiDung = noiDung == null ? "" : noiDung.trim();
        if (soSao >= 1 && soSao <= 5 && !noiDung.isEmpty()) {
            if (noiDung.length() > 500) {
                noiDung = noiDung.substring(0, 500);
            }
            DanhGiaDAO.themHoacCapNhat(maPhim, user.getMaTaiKhoan(), soSao, noiDung);
        }

        // Ve lai trang chi tiet phim, mo san muc LICH CHIEU (?xem=1).
        response.sendRedirect(request.getContextPath()
                + "/movie-detail?id=" + maPhim + "&xem=1");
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
