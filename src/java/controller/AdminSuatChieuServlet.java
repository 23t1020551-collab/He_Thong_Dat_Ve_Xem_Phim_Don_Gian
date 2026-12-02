// Servlet danh sach suat chieu (admin).
// URL: /admin/suat-chieu — chi ADMIN.
// ?action=xoa&id=... : xoa 1 suat chieu roi ve lai danh sach.
package controller;

import dao.SuatChieuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import utils.AuthHelper;

@WebServlet("/admin/suat-chieu")
public class AdminSuatChieuServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if ("xoa".equals(request.getParameter("action"))) {
            int id = parseInt(request.getParameter("id"), 0);
            if (id > 0) {
                SuatChieuDAO.xoa(id);
            }
            response.sendRedirect(request.getContextPath() + "/admin/suat-chieu");
            return;
        }

        request.setAttribute("dsSuatChieu", SuatChieuDAO.getAll());
        request.getRequestDispatcher("/admin/suat-chieu-list.jsp").forward(request, response);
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
