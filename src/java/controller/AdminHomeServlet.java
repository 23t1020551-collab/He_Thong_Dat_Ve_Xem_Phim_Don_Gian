// Servlet trang chu admin (khong co dat ve).
// URL: /admin/home — chi ADMIN.
// Admin dang nhap vao thang day (xem LoginServlet).
// Trang chi hien luoi poster phim, chia 2 muc: PHIM DANG CHIEU o tren,
// PHIM SAP CHIEU o duoi (khong co thanh dat ve nhanh nhu trang khach).
package controller;

import dao.PhimDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Phim;
import utils.AuthHelper;

@WebServlet("/admin/home")
public class AdminHomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Chia phim dang hien thi thanh 2 muc theo trang thai.
        List<Phim> dangChieu = new ArrayList<>();
        List<Phim> sapChieu = new ArrayList<>();
        for (Phim p : PhimDAO.getAllHienThi()) {
            if ("DANG_CHIEU".equals(p.getTrangThai())) {
                dangChieu.add(p);
            } else if ("SAP_CHIEU".equals(p.getTrangThai())) {
                sapChieu.add(p);
            }
        }
        request.setAttribute("dsDangChieu", dangChieu);
        request.setAttribute("dsSapChieu", sapChieu);
        request.getRequestDispatcher("/admin/home.jsp").forward(request, response);
    }
}
