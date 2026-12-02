// Servlet form them / sua ma giam gia (admin).
// URL: /admin/ma-giam-gia-form — chi ADMIN.
// GET: ?id=... de sua (khong co id = them moi).
// POST: luu (maKhuyenMai > 0 thi cap nhat, khong thi them moi).
// Luu y: ma_code la UNIQUE nen them ma trung se that bai o DAO.
package controller;

import dao.MaGiamGiaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import model.MaGiamGia;
import utils.AuthHelper;

@WebServlet("/admin/ma-giam-gia-form")
public class MaGiamGiaFormServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int id = parseInt(request.getParameter("id"), 0);
        MaGiamGia ma = id > 0 ? MaGiamGiaDAO.getById(id) : null;
        if (ma == null) {
            ma = new MaGiamGia();
            ma.setTrangThai(1);
        }
        request.setAttribute("ma", ma);
        request.getRequestDispatcher("/admin/ma-giam-gia-form.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        MaGiamGia ma = napMaTuForm(request);

        // Validate: ma code bat buoc, phan tram giam 1..100.
        if (ma.getMaCode() == null || ma.getMaCode().trim().isEmpty()) {
            request.setAttribute("error", "Mã code không được để trống.");
            request.setAttribute("ma", ma);
            request.getRequestDispatcher("/admin/ma-giam-gia-form.jsp").forward(request, response);
            return;
        }
        if (ma.getPhanTramGiam() < 1 || ma.getPhanTramGiam() > 100) {
            request.setAttribute("error", "Phần trăm giảm phải từ 1 đến 100.");
            request.setAttribute("ma", ma);
            request.getRequestDispatcher("/admin/ma-giam-gia-form.jsp").forward(request, response);
            return;
        }

        boolean ok = ma.getMaKhuyenMai() > 0
                ? MaGiamGiaDAO.capNhat(ma) : MaGiamGiaDAO.them(ma);
        if (!ok) {
            // Thuong la do ma code bi trung (UNIQUE).
            request.setAttribute("error", "Không lưu được. Có thể mã code đã tồn tại.");
            request.setAttribute("ma", ma);
            request.getRequestDispatcher("/admin/ma-giam-gia-form.jsp").forward(request, response);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/admin/ma-giam-gia");
    }

    // Doc cac truong tu form vao object MaGiamGia (maKhuyenMai = 0 nghia la them moi).
    private MaGiamGia napMaTuForm(HttpServletRequest request) {
        MaGiamGia m = new MaGiamGia();
        m.setMaKhuyenMai(parseInt(request.getParameter("maKhuyenMai"), 0));
        m.setMaCode(trim(request.getParameter("maCode")));
        m.setPhanTramGiam(parseInt(request.getParameter("phanTramGiam"), 0));
        m.setGiaTriDonToiThieu(parseDouble(request.getParameter("giaTriDonToiThieu"), 0));
        m.setSoLuong(parseInt(request.getParameter("soLuong"), 0));
        m.setNgayBatDau(parseDate(request.getParameter("ngayBatDau")));
        m.setNgayKetThuc(parseDate(request.getParameter("ngayKetThuc")));
        m.setTrangThai(parseInt(request.getParameter("trangThai"), 1));
        return m;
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
}
