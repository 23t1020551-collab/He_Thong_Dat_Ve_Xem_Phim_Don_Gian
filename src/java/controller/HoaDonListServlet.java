// Servlet danh sach hoa don (admin).
// URL: /admin/hoa-don — chi ADMIN.
// ?action=xac-nhan&id=... : nhan vien xac nhan da nhan tien chuyen khoan
//   (don CHO_THANH_TOAN -> DA_THANH_TOAN), khach se thay "Da thanh toan"
//   tren trang Lich su dat ve cua minh.
// ?action=huy&id=... : huy don dang cho thanh toan (ghe duoc mo lai).
package controller;

import dao.HoaDonDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import utils.AuthHelper;

@WebServlet("/admin/hoa-don")
public class HoaDonListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Xac nhan da nhan tien chuyen khoan cho don dang cho.
        String action = request.getParameter("action");
        if ("xac-nhan".equals(action)) {
            int id = parseInt(request.getParameter("id"), 0);
            if (id > 0) {
                HoaDonDAO.xacNhanThanhToan(id);
            }
            response.sendRedirect(request.getContextPath() + "/admin/hoa-don");
            return;
        }

        // Huy don dang cho thanh toan (ghe cua don se duoc mo lai).
        if ("huy".equals(action)) {
            int id = parseInt(request.getParameter("id"), 0);
            if (id > 0) {
                HoaDonDAO.huyHoaDon(id);
            }
            response.sendRedirect(request.getContextPath() + "/admin/hoa-don");
            return;
        }

        request.setAttribute("dsHoaDon", HoaDonDAO.getAll());
        request.getRequestDispatcher("/admin/hoa-don-list.jsp").forward(request, response);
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
