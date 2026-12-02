// Servlet ho so ca nhan.
// URL: /profile — YEU CAU DANG NHAP.
// GET: hien form (JSP doc user tu sessionScope.user).
// POST: cap nhat ho ten / sdt / gioi tinh / ngay sinh.
package controller;

import dao.TaiKhoanDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Date;
import model.TaiKhoan;
import utils.AuthHelper;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AuthHelper.getUser(request.getSession(false)) == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        request.getRequestDispatcher("/views/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Cap nhat cac truong cho phep sua tren object user trong session.
        user.setHoTen(trim(request.getParameter("hoTen")));
        user.setSoDienThoai(trim(request.getParameter("soDienThoai")));
        user.setGioiTinh(trim(request.getParameter("gioiTinh")));
        user.setNgaySinh(parseDate(request.getParameter("ngaySinh")));

        boolean ok = TaiKhoanDAO.capNhatHoSo(user);
        if (ok) {
            // Cap nhat lai session de header/trang khac hien ten moi ngay.
            session.setAttribute("user", user);
            request.setAttribute("thongBao", "Cập nhật hồ sơ thành công.");
        } else {
            request.setAttribute("error",
                    "Cập nhật hồ sơ thất bại. Số điện thoại có thể đã được dùng.");
        }
        request.getRequestDispatcher("/views/profile.jsp").forward(request, response);
    }

    // Trim an toan (null -> "").
    private String trim(String s) {
        return s == null ? "" : s.trim();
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
