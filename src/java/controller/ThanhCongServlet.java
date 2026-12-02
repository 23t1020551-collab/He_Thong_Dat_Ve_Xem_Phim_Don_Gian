// Servlet trang dat ve thanh cong: hien cac ve vua dat xong.
// URL: /thanh-cong — YEU CAU DANG NHAP, doc ma hoa don tu session.
package controller;

import dao.ChiTietMonAnDAO;
import dao.HoaDonDAO;
import dao.VeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.ChiTietMonAn;
import model.HoaDon;
import model.TaiKhoan;
import model.Ve;
import utils.AuthHelper;
import utils.BanQuayHelper;

@WebServlet("/thanh-cong")
public class ThanhCongServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Ma hoa don lay tu session (di tu checkout) hoac tu ?maHoaDon=
        // (di tu trang cho chuyen khoan sau khi bam "Toi da chuyen khoan").
        Integer maHoaDon = (Integer) session.getAttribute("maHoaDonMoi");
        String paramMaHd = request.getParameter("maHoaDon");
        if (paramMaHd != null && !paramMaHd.trim().isEmpty()) {
            try {
                maHoaDon = Integer.parseInt(paramMaHd.trim());
            } catch (NumberFormatException e) {
                // Giu lai ma hoa don tu session.
            }
        }
        if (maHoaDon == null) {
            response.sendRedirect(request.getContextPath() + "/history");
            return;
        }

        // Chi cho xem hoa don cua dung user nay (hoac don ban tai quay cua
        // Khach vang lai neu dang la nhan vien).
        HoaDon hoaDon = HoaDonDAO.getById(maHoaDon);
        if (hoaDon == null || !BanQuayHelper.coQuyenXemDon(session, hoaDon.getMaTaiKhoan())) {
            response.sendRedirect(request.getContextPath() + "/history");
            return;
        }
        request.setAttribute("hoaDon", hoaDon);
        request.setAttribute("laDonBanQuay",
                BanQuayHelper.laDonBanQuay(session, hoaDon.getMaTaiKhoan()));

        // Loc ve cua hoa don vua tao trong toan bo ve cua chu hoa don
        // (don ban tai quay thi chu don la Khach vang lai, khong phai nhan vien).
        List<Ve> dsVe = new ArrayList<>();
        for (Ve v : VeDAO.getVeChiTietByUser(hoaDon.getMaTaiKhoan())) {
            if (v.getMaHoaDon() == maHoaDon) {
                dsVe.add(v);
            }
        }

        request.setAttribute("dsVe", dsVe);
        request.setAttribute("maHoaDon", maHoaDon);
        // Bap nuoc / do an kem theo hoa don (neu co) de hien o trang thanh cong.
        List<ChiTietMonAn> dsMonAn = ChiTietMonAnDAO.getByHoaDon(maHoaDon);
        double tongTienMonAn = 0;
        for (ChiTietMonAn c : dsMonAn) {
            tongTienMonAn += c.getThanhTien();
        }
        request.setAttribute("dsMonAn", dsMonAn);
        request.setAttribute("tongTienMonAn", tongTienMonAn);
        request.getRequestDispatcher("/views/thanh-cong.jsp").forward(request, response);
    }
}
