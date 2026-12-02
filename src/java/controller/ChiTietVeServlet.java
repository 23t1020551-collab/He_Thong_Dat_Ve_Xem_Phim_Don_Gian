// Servlet chi tiet 1 ve (kem QR).
// URL: /chi-tiet-ve?id=... — YEU CAU DANG NHAP.
// Khach chi xem duoc ve cua minh; ADMIN xem duoc moi ve.
package controller;

import dao.VeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.TaiKhoan;
import model.Ve;
import utils.AuthHelper;
import utils.BanQuayHelper;

@WebServlet("/chi-tiet-ve")
public class ChiTietVeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int id = parseInt(request.getParameter("id"), 0);
        Ve ve = null;
        if (id > 0) {
            if (AuthHelper.isAdmin(session)) {
                ve = VeDAO.getVeChiTietByIdAdmin(id);
            } else {
                ve = VeDAO.getVeChiTietById(id, user.getMaTaiKhoan());
                // Nhan vien xem ve ban tai quay: ve cua Khach vang lai.
                if (ve == null && AuthHelper.isNhanVien(session)) {
                    int maKhachVangLai = BanQuayHelper.layMaTaiKhoanKhachVangLai();
                    if (maKhachVangLai > 0) {
                        ve = VeDAO.getVeChiTietById(id, maKhachVangLai);
                    }
                }
            }
        }
        if (ve == null) {
            response.sendRedirect(request.getContextPath() + "/history");
            return;
        }

        request.setAttribute("ve", ve);
        request.getRequestDispatcher("/views/chi-tiet-ve.jsp").forward(request, response);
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
