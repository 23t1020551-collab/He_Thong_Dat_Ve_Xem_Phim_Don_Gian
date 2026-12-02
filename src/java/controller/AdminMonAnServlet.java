// Servlet danh sach mon an (admin).
// URL: /admin/mon-an — chi ADMIN.
// ?action=ngung&id=... : ngung ban 1 mon; ?action=ban&id=... : ban lai.
package controller;

import dao.MonAnDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import utils.AuthHelper;

@WebServlet("/admin/mon-an")
public class AdminMonAnServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Ngung ban / ban lai: doi trang thai mon an.
        String action = request.getParameter("action");
        if ("ngung".equals(action) || "ban".equals(action)) {
            int id = parseInt(request.getParameter("id"), 0);
            if (id > 0) {
                MonAnDAO.doiTrangThai(id, "ban".equals(action) ? 1 : 0);
            }
            response.sendRedirect(request.getContextPath() + "/admin/mon-an");
            return;
        }

        request.setAttribute("dsMonAn", MonAnDAO.getAll());
        request.getRequestDispatcher("/admin/mon-an-list.jsp").forward(request, response);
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
