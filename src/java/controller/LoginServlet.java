// Servlet dang nhap.
// URL: /login — GET hien form, POST xu ly dang nhap.
package controller;

import dao.TaiKhoanDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.TaiKhoan;
import utils.AuthHelper;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Da dang nhap roi thi ve trang chu theo vai tro, khong can vao lai trang login.
        TaiKhoan daDangNhap = AuthHelper.getUser(request.getSession(false));
        if (daDangNhap != null) {
            if ("ADMIN".equalsIgnoreCase(daDangNhap.getVaiTro())) {
                response.sendRedirect(request.getContextPath() + "/admin/home");
            } else if ("NHAN_VIEN".equalsIgnoreCase(daDangNhap.getVaiTro())) {
                response.sendRedirect(request.getContextPath() + "/nhan-vien/home");
            } else {
                response.sendRedirect(request.getContextPath() + "/movies");
            }
            return;
        }
        request.setAttribute("tab", "login");
        request.getRequestDispatcher("/views/auth.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String matKhau = request.getParameter("matKhau");

        TaiKhoan user = null;
        if (email != null && !email.trim().isEmpty()) {
            user = TaiKhoanDAO.getByEmail(email.trim());
        }

        // Sai email, sai mat khau hoac tai khoan bi khoa (trangThai != 1)
        // deu bao chung 1 loi (khong tiet lo tai khoan co ton tai hay khong).
        if (user == null || matKhau == null
                || !matKhau.equals(user.getMatKhau()) || user.getTrangThai() != 1) {
            request.setAttribute("error", "Email hoặc mật khẩu không đúng.");
            request.setAttribute("tab", "login");
            request.getRequestDispatcher("/views/auth.jsp").forward(request, response);
            return;
        }

        // Dang nhap thanh cong: luu user vao session.
        HttpSession session = request.getSession();
        session.setAttribute("user", user);
        // Dang nhap thanh cong theo vai tro:
        // ADMIN -> trang chu admin (/admin/home, khong co dat ve),
        // NHAN_VIEN -> trang nhan vien (/nhan-vien/home, xac nhan
        // chuyen khoan + ban ve tai quay, khong dung tai khoan admin),
        // KHACH_HANG -> trang chu khach (/movies).
        if ("ADMIN".equalsIgnoreCase(user.getVaiTro())) {
            response.sendRedirect(request.getContextPath() + "/admin/home");
        } else if ("NHAN_VIEN".equalsIgnoreCase(user.getVaiTro())) {
            response.sendRedirect(request.getContextPath() + "/nhan-vien/home");
        } else {
            response.sendRedirect(request.getContextPath() + "/movies");
        }
    }
}
