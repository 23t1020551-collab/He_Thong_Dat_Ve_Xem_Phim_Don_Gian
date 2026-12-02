// Servlet dang ky tai khoan khach hang.
// URL: /register — GET hien form, POST xu ly dang ky.
package controller;

import dao.TaiKhoanDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.TaiKhoan;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("tab", "register");
        request.getRequestDispatcher("/views/auth.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String hoTen = trim(request.getParameter("hoTen"));
        String email = trim(request.getParameter("email"));
        String soDienThoai = trim(request.getParameter("soDienThoai"));
        String matKhau = request.getParameter("matKhau");
        String xacNhan = request.getParameter("xacNhan");

        // Validate du lieu nhap.
        String error = null;
        if (hoTen.isEmpty() || email.isEmpty() || matKhau == null || matKhau.isEmpty()) {
            error = "Vui lòng nhập đầy đủ họ tên, email và mật khẩu.";
        } else if (!matKhau.equals(xacNhan)) {
            error = "Mật khẩu xác nhận không khớp.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("tab", "register");
            request.getRequestDispatcher("/views/auth.jsp").forward(request, response);
            return;
        }

        // Tai khoan moi mac dinh la KHACH_HANG, trang thai hoat dong (1).
        TaiKhoan tk = new TaiKhoan();
        tk.setHoTen(hoTen);
        tk.setEmail(email);
        tk.setSoDienThoai(soDienThoai);
        tk.setMatKhau(matKhau);
        tk.setVaiTro("KHACH_HANG");
        tk.setTrangThai(1);

        // dangKy tra false khi trung email hoac so dien thoai (UNIQUE trong DB).
        boolean ok = TaiKhoanDAO.dangKy(tk);
        if (!ok) {
            request.setAttribute("error", "Email hoặc số điện thoại đã được dùng.");
            request.setAttribute("tab", "register");
            request.getRequestDispatcher("/views/auth.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/login");
    }

    // Trim an toan (null -> "").
    private String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
