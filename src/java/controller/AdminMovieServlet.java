// Servlet danh sach phim (admin).
// URL: /admin/movies — chi ADMIN.
// ?action=ngung&id=... : ngung chieu 1 phim roi ve lai danh sach.
// ?action=chieu&id=... : chuyen phim sang DANG_CHIEU (cho chieu / chieu lai).
package controller;

import dao.PhimDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import utils.AuthHelper;

@WebServlet("/admin/movies")
public class AdminMovieServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Ngung chieu: doi trang thai phim sang NGUNG_CHIEU.
        if ("ngung".equals(request.getParameter("action"))) {
            int id = parseInt(request.getParameter("id"), 0);
            if (id > 0) {
                PhimDAO.ngungChieu(id);
            }
            response.sendRedirect(request.getContextPath() + "/admin/movies");
            return;
        }

        // Cho chieu / chieu lai: doi trang thai phim sang DANG_CHIEU.
        if ("chieu".equals(request.getParameter("action"))) {
            int id = parseInt(request.getParameter("id"), 0);
            if (id > 0) {
                PhimDAO.doiTrangThai(id, "DANG_CHIEU");
            }
            response.sendRedirect(request.getContextPath() + "/admin/movies");
            return;
        }

        request.setAttribute("dsPhim", PhimDAO.getAll());
        request.getRequestDispatcher("/admin/movie-list.jsp").forward(request, response);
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
