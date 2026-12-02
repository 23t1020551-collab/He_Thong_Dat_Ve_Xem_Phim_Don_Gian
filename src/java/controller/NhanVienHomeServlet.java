// Servlet trang nhan vien: don chuyen khoan dang cho xac nhan.
// URL: /nhan-vien/home — chi NHAN_VIEN (admin dung /admin/hoa-don,
// nhan vien KHONG dung tai khoan admin).
package controller;

import dao.HoaDonDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.HoaDon;
import utils.AuthHelper;

@WebServlet("/nhan-vien/home")
public class NhanVienHomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isNhanVien(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Ve trang chu nhan vien thi ket thuc luot ban quay dang do
        // (neu nhan vien bo giua chung thi co "banVeQuay" khong keo dai
        // sang luot dat ve ca nhan sau do).
        request.getSession(false).removeAttribute("banVeQuay");

        // Don chuyen khoan dang cho nhan vien xac nhan da nhan tien.
        List<HoaDon> dsCho = new ArrayList<>();
        for (HoaDon hd : HoaDonDAO.getAll()) {
            if ("CHO_THANH_TOAN".equals(hd.getTrangThaiThanhToan())) {
                dsCho.add(hd);
            }
        }
        request.setAttribute("dsCho", dsCho);
        request.getRequestDispatcher("/nhan-vien/home.jsp").forward(request, response);
    }
}
