// Servlet form them suat chieu (admin).
// URL: /admin/suat-chieu-form — chi ADMIN.
// GET: nap danh sach phim + phong cho 2 o chon tren form.
// POST: validate roi them suat chieu moi.
package controller;

import dao.PhimDAO;
import dao.PhongChieuDAO;
import dao.SuatChieuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.sql.Time;
import model.SuatChieu;
import utils.AuthHelper;

@WebServlet("/admin/suat-chieu-form")
public class SuatChieuFormServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        napDuLieuForm(request);
        request.getRequestDispatcher("/admin/suat-chieu-form.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        SuatChieu sc = new SuatChieu();
        sc.setMaPhim(parseInt(request.getParameter("maPhim"), 0));
        sc.setMaPhong(parseInt(request.getParameter("maPhong"), 0));
        sc.setNgayChieu(parseDate(request.getParameter("ngayChieu")));
        sc.setGioBatDau(parseTime(request.getParameter("gioBatDau")));
        sc.setGioKetThuc(parseTime(request.getParameter("gioKetThuc")));
        sc.setGiaVe(parseDouble(request.getParameter("giaVe"), 0));

        // Validate co ban: phai chon phim + phong, du ngay/gio, gia ve > 0.
        String error = null;
        if (sc.getMaPhim() <= 0 || sc.getMaPhong() <= 0) {
            error = "Vui lòng chọn phim và phòng chiếu.";
        } else if (sc.getNgayChieu() == null || sc.getGioBatDau() == null
                || sc.getGioKetThuc() == null) {
            error = "Vui lòng nhập đầy đủ ngày chiếu, giờ bắt đầu và giờ kết thúc.";
        } else if (sc.getGiaVe() <= 0) {
            error = "Giá vé phải lớn hơn 0.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("suatChieu", sc);
            napDuLieuForm(request);
            request.getRequestDispatcher("/admin/suat-chieu-form.jsp").forward(request, response);
            return;
        }

        SuatChieuDAO.them(sc);
        response.sendRedirect(request.getContextPath() + "/admin/suat-chieu");
    }

    // Nap danh sach phim + phong cho form (dung ca GET lan POST loi).
    private void napDuLieuForm(HttpServletRequest request) {
        request.setAttribute("dsPhim", PhimDAO.getAll());
        request.setAttribute("dsPhong", PhongChieuDAO.getAll());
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

    // Parse so thuc, loi thi tra gia tri mac dinh (khong nem exception).
    private double parseDouble(String s, double macDinh) {
        if (s == null || s.trim().isEmpty()) {
            return macDinh;
        }
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return macDinh;
        }
    }

    // Parse ngay dang yyyy-MM-dd, loi thi tra null.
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

    // Parse gio: input HTML type="time" tra "HH:mm" nen them ":00" cho du
    // dinh dang "HH:mm:ss" cua Time.valueOf; loi thi tra null.
    private Time parseTime(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        String t = s.trim();
        if (t.length() == 5) {
            t += ":00";
        }
        try {
            return Time.valueOf(t);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
