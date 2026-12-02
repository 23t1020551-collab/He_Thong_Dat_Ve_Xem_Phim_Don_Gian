// Servlet danh sach hoa don cho nhan vien (xac nhan chuyen khoan).
// URL: /nhan-vien/hoa-don — chi NHAN_VIEN (admin dung /admin/hoa-don).
// ?action=xac-nhan&id=... : xac nhan da nhan tien chuyen khoan
//   (don CHO_THANH_TOAN -> DA_THANH_TOAN, khach thay "Da thanh toan").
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

@WebServlet("/nhan-vien/hoa-don")
public class NhanVienHoaDonServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isNhanVien(request.getSession(false))) {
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
            response.sendRedirect(request.getContextPath() + "/nhan-vien/hoa-don");
            return;
        }

        // Huy don dang cho thanh toan (ghe cua don se duoc mo lai).
        if ("huy".equals(action)) {
            int id = parseInt(request.getParameter("id"), 0);
            if (id > 0) {
                HoaDonDAO.huyHoaDon(id);
            }
            response.sendRedirect(request.getContextPath() + "/nhan-vien/hoa-don");
            return;
        }

        request.setAttribute("dsHoaDon", HoaDonDAO.getAll());
        request.getRequestDispatcher("/nhan-vien/hoa-don-list.jsp").forward(request, response);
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
