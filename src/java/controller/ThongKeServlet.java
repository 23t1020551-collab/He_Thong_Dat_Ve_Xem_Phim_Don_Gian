// Servlet thong ke doanh thu (admin).
// URL: /admin/thong-ke?tuNgay=...&denNgay=...&maPhim=...&maPhong=... — chi ADMIN.
// Khong truyen ngay (hoac sai dinh dang) = thong ke toan bo thoi gian.
// maPhim / maPhong = 0 (mac dinh) nghia la tat ca.
package controller;

import dao.PhimDAO;
import dao.PhongChieuDAO;
import dao.ThongKeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import utils.AuthHelper;

@WebServlet("/admin/thong-ke")
public class ThongKeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Date tuNgay = parseDate(request.getParameter("tuNgay"));
        Date denNgay = parseDate(request.getParameter("denNgay"));
        int maPhim = parseInt(request.getParameter("maPhim"), 0);
        int maPhong = parseInt(request.getParameter("maPhong"), 0);

        request.setAttribute("tong", ThongKeDAO.getTong(tuNgay, denNgay, maPhim, maPhong));
        request.setAttribute("chiTiet", ThongKeDAO.getTheoPhim(tuNgay, denNgay, maPhim, maPhong));
        // Ghe trong theo tung suat chieu + doanh so theo tung suat chieu
        // (dung chung bo loc ngay/phim/phong o tren).
        request.setAttribute("gheTrong", ThongKeDAO.getGheTrongTheoSuat(tuNgay, denNgay, maPhim, maPhong));
        request.setAttribute("doanhThuSuat", ThongKeDAO.getDoanhThuTheoSuat(tuNgay, denNgay, maPhim, maPhong));
        request.setAttribute("tuNgay", tuNgay);
        request.setAttribute("denNgay", denNgay);
        request.setAttribute("maPhimChon", maPhim);
        request.setAttribute("maPhongChon", maPhong);
        request.setAttribute("dsPhim", PhimDAO.getAll());
        request.setAttribute("dsPhong", PhongChieuDAO.getAll());
        request.getRequestDispatcher("/admin/thong-ke-doanh-thu.jsp").forward(request, response);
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

    // Parse ngay dang yyyy-MM-dd, loi thi tra null (nghia la khong loc).
    private Date parseDate(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        try {
            return Date.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
