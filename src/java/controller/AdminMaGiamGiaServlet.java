// Servlet danh sach ma giam gia (admin).
// URL: /admin/ma-giam-gia — chi ADMIN.
// ?action=ngung&id=... : tat 1 ma; ?action=bat&id=... : bat lai 1 ma.
package controller;

import dao.MaGiamGiaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import utils.AuthHelper;

@WebServlet("/admin/ma-giam-gia")
public class AdminMaGiamGiaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Tat / bat lai: doi trang thai ma giam gia.
        String action = request.getParameter("action");
        if ("ngung".equals(action) || "bat".equals(action)) {
            int id = parseInt(request.getParameter("id"), 0);
            if (id > 0) {
                MaGiamGiaDAO.doiTrangThai(id, "bat".equals(action) ? 1 : 0);
            }
            response.sendRedirect(request.getContextPath() + "/admin/ma-giam-gia");
            return;
        }

        request.setAttribute("dsMa", MaGiamGiaDAO.getAll());
        request.getRequestDispatcher("/admin/ma-giam-gia-list.jsp").forward(request, response);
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
