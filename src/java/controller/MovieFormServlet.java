// Servlet form them / sua phim (admin).
// URL: /admin/movie-form — chi ADMIN.
// GET: ?id=... de sua (khong co id = them moi).
// POST: luu (maPhim > 0 thi cap nhat, khong thi them moi).
package controller;

import dao.PhimDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import model.Phim;
import utils.AuthHelper;

@WebServlet("/admin/movie-form")
public class MovieFormServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int id = parseInt(request.getParameter("id"), 0);
        Phim phim = id > 0 ? PhimDAO.getById(id) : null;
        if (phim == null) {
            phim = new Phim();
        }
        request.setAttribute("phim", phim);
        request.getRequestDispatcher("/admin/movie-form.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Phim phim = napPhimTuForm(request);

        // Validate: ten phim bat buoc.
        if (phim.getTenPhim() == null || phim.getTenPhim().trim().isEmpty()) {
            request.setAttribute("error", "Tên phim không được để trống.");
            request.setAttribute("phim", phim);
            request.getRequestDispatcher("/admin/movie-form.jsp").forward(request, response);
            return;
        }

        if (phim.getMaPhim() > 0) {
            PhimDAO.capNhat(phim);
        } else {
            PhimDAO.them(phim);
        }
        response.sendRedirect(request.getContextPath() + "/admin/movies");
    }

    // Doc cac truong tu form vao object Phim (maPhim = 0 nghia la them moi).
    private Phim napPhimTuForm(HttpServletRequest request) {
        Phim phim = new Phim();
        phim.setMaPhim(parseInt(request.getParameter("maPhim"), 0));
        phim.setTenPhim(trim(request.getParameter("tenPhim")));
        phim.setTheLoai(trim(request.getParameter("theLoai")));
        phim.setThoiLuong(parseInt(request.getParameter("thoiLuong"), 0));
        phim.setDaoDien(trim(request.getParameter("daoDien")));
        phim.setDienVien(trim(request.getParameter("dienVien")));
        phim.setQuocGia(trim(request.getParameter("quocGia")));
        phim.setNgayKhoiChieu(parseDate(request.getParameter("ngayKhoiChieu")));
        phim.setGioiHanTuoi(parseIntObj(request.getParameter("gioiHanTuoi")));
        phim.setMoTa(trim(request.getParameter("moTa")));
        phim.setTrailer(trim(request.getParameter("trailer")));
        phim.setPoster(trim(request.getParameter("poster")));
        String trangThai = trim(request.getParameter("trangThai"));
        phim.setTrangThai(trangThai.isEmpty() ? "SAP_CHIEU" : trangThai);
        return phim;
    }

    // Trim an toan (null -> "").
    private String trim(String s) {
        return s == null ? "" : s.trim();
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

    // Parse so nguyen dang Integer (null neu rong hoac sai dinh dang).
    private Integer parseIntObj(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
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
}
