// Servlet lich su dat ve cua user dang dang nhap.
// URL: /history — YEU CAU DANG NHAP.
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
import utils.AuthHelper;

@WebServlet("/history")
public class HistoryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        request.setAttribute("dsVe", VeDAO.getVeChiTietByUser(user.getMaTaiKhoan()));
        request.getRequestDispatcher("/views/history.jsp").forward(request, response);
    }
}
