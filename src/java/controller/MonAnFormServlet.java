// Servlet form them / sua mon an (admin).
// URL: /admin/mon-an-form — chi ADMIN.
// GET: ?id=... de sua (khong co id = them moi).
// POST: luu (maMonAn > 0 thi cap nhat, khong thi them moi).
package controller;

import dao.MonAnDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.MonAn;
import utils.AuthHelper;

@WebServlet("/admin/mon-an-form")
public class MonAnFormServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int id = parseInt(request.getParameter("id"), 0);
        MonAn monAn = id > 0 ? MonAnDAO.getById(id) : null;
        if (monAn == null) {
            monAn = new MonAn();
            monAn.setTrangThai(1);
        }
        request.setAttribute("monAn", monAn);
        request.getRequestDispatcher("/admin/mon-an-form.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        MonAn monAn = napMonAnTuForm(request);

        // Validate: ten mon bat buoc, gia phai > 0.
        if (monAn.getTenMon() == null || monAn.getTenMon().trim().isEmpty()) {
            request.setAttribute("error", "Tên món không được để trống.");
            request.setAttribute("monAn", monAn);
            request.getRequestDispatcher("/admin/mon-an-form.jsp").forward(request, response);
            return;
        }
        if (monAn.getGia() <= 0) {
            request.setAttribute("error", "Giá món phải lớn hơn 0.");
            request.setAttribute("monAn", monAn);
            request.getRequestDispatcher("/admin/mon-an-form.jsp").forward(request, response);
            return;
        }

        if (monAn.getMaMonAn() > 0) {
            MonAnDAO.capNhat(monAn);
        } else {
            MonAnDAO.them(monAn);
        }
        response.sendRedirect(request.getContextPath() + "/admin/mon-an");
    }

    // Doc cac truong tu form vao object MonAn (maMonAn = 0 nghia la them moi).
    private MonAn napMonAnTuForm(HttpServletRequest request) {
        MonAn m = new MonAn();
        m.setMaMonAn(parseInt(request.getParameter("maMonAn"), 0));
        m.setTenMon(trim(request.getParameter("tenMon")));
        m.setGia(parseDouble(request.getParameter("gia"), 0));
        m.setSoLuong(parseInt(request.getParameter("soLuong"), 0));
        m.setHinhAnh(trim(request.getParameter("hinhAnh")));
        m.setMoTa(trim(request.getParameter("moTa")));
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
}
