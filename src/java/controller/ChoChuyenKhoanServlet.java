// Servlet trang cho chuyen khoan: hien ma VietQR de khach quet chuyen tien.
// URL: /cho-chuyen-khoan?maHoaDon=... — YEU CAU DANG NHAP.
// Chi hien khi don do la cua dung user nay, phuong thuc CHUYEN_KHOAN
// va trang thai CHO_THANH_TOAN (don da duoc xac nhan thi ve /thanh-cong).
// Noi dung chuyen khoan: "DATVE" + ma hoa don (khong dau, khong khoang trang)
// de nhan vien doi soat tien ve theo ma hoa don.
package controller;

import dao.HoaDonDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.HoaDon;
import model.TaiKhoan;
import utils.AuthHelper;
import utils.BanQuayHelper;
import utils.VietQrUtil;

@WebServlet("/cho-chuyen-khoan")
public class ChoChuyenKhoanServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int maHoaDon = parseInt(request.getParameter("maHoaDon"), 0);
        HoaDon hoaDon = maHoaDon > 0 ? HoaDonDAO.getById(maHoaDon) : null;
        // Don khong ton tai, khong phai cua user nay (tru don ban tai quay
        // cua Khach vang lai ma nhan vien dang xu ly), khong phai chuyen khoan
        // hoac da qua buoc cho -> ve lich su (khong lo thong tin don nguoi khac).
        if (hoaDon == null || !BanQuayHelper.coQuyenXemDon(session, hoaDon.getMaTaiKhoan())
                || !"CHUYEN_KHOAN".equals(hoaDon.getPhuongThucThanhToan())
                || !"CHO_THANH_TOAN".equals(hoaDon.getTrangThaiThanhToan())) {
            response.sendRedirect(request.getContextPath() + "/history");
            return;
        }

        // Nhan vien ban tai quay: khach da chuyen khoan xong, nhan vien bam
        // xac nhan da nhan tien thi don thanh DA_THANH_TOAN roi sang trang
        // thanh cong de in ve cho khach.
        if ("xac-nhan".equals(request.getParameter("action"))
                && BanQuayHelper.laDonBanQuay(session, hoaDon.getMaTaiKhoan())) {
            HoaDonDAO.xacNhanThanhToan(maHoaDon);
            response.sendRedirect(request.getContextPath()
                    + "/thanh-cong?maHoaDon=" + maHoaDon);
            return;
        }

        request.setAttribute("hoaDon", hoaDon);
        request.setAttribute("laDonBanQuay",
                BanQuayHelper.laDonBanQuay(session, hoaDon.getMaTaiKhoan()));
        request.setAttribute("qrUrl",
                VietQrUtil.taoUrlQr(hoaDon.getTongTien(), "DATVE" + maHoaDon));
        request.setAttribute("noiDungCk", "DATVE" + maHoaDon);
        // Thong tin tai khoan nhan tien (lay tu ThanhToanConfig de JSP
        // khong ghi cung, doi config la trang tu doi theo).
        request.setAttribute("tenNganHang", utils.ThanhToanConfig.TEN_NGAN_HANG);
        request.setAttribute("soTaiKhoan", utils.ThanhToanConfig.SO_TAI_KHOAN);
        request.setAttribute("tenTaiKhoan", utils.ThanhToanConfig.TEN_TAI_KHOAN);
        request.getRequestDispatcher("/views/cho-chuyen-khoan.jsp").forward(request, response);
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
