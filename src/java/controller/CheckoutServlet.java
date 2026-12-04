// Servlet thanh toan / chot dat ve.
// URL: /checkout — chi doPost, YEU CAU DANG NHAP.
// Goi BookingService.datVe (transaction: tao hoa don + ve + mon an + xoa giu ghe).
package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import model.SuatChieu;
import model.TaiKhoan;
import model.Ve;
import service.BookingService;
import dao.SuatChieuDAO;
import dao.TaiKhoanDAO;
import utils.AuthHelper;
import utils.BanQuayHelper;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Phuong thuc thanh toan: TIEN_MAT hoac CHUYEN_KHOAN.
        // Mac dinh CHUYEN_KHOAN (khach dat online chi co cach nay).
        String phuongThuc = request.getParameter("phuongThuc");
        if (!"CHUYEN_KHOAN".equals(phuongThuc) && !"TIEN_MAT".equals(phuongThuc)) {
            phuongThuc = "CHUYEN_KHOAN";
        }

        Integer maSuatChieu = (Integer) session.getAttribute("maSuatChieu");
        @SuppressWarnings("unchecked")
        List<Integer> gheDaChon = (List<Integer>) session.getAttribute("gheDaChon");
        if (maSuatChieu == null || gheDaChon == null || gheDaChon.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/movies");
            return;
        }

        // Bap nuoc / do an kem da chon o man hinh chon mon an (luu trong session).
        // Gia lay lai tu DB o BookingService nen khach khong sua duoc gia.
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> dsMonAn =
                (Map<Integer, Integer>) session.getAttribute("monAnDaChon");

        try {
            // Khach dat online khong co phan thanh toan bang tien mat
            // (chi ban ve tai quay moi thu tien mat) — chan ca truong hop
            // goi truc tiep /checkout bang POST gia.
            if (!BanQuayHelper.dangBanQuay(session) && "TIEN_MAT".equals(phuongThuc)) {
                throw new Exception("Khách đặt vé online chỉ thanh toán bằng chuyển khoản.");
            }
            // Ban ve tai quay: don ghi vao tai khoan Khach vang lai (xem BanQuayHelper).
            // Neu chua tao tai khoan do thi bao loi ro rang (chay TAO-NHAN-VIEN.sql).
            if (BanQuayHelper.dangBanQuay(session)
                    && TaiKhoanDAO.getByEmail(BanQuayHelper.EMAIL_KHACH_VANG_LAI) == null) {
                throw new Exception("Chưa tạo tài khoản Khách vãng lai. Chạy file TAO-NHAN-VIEN.sql trong phpMyAdmin trước.");
            }
            List<Ve> dsVe = BookingService.datVe(
                    BanQuayHelper.layMaTaiKhoan(session), maSuatChieu, gheDaChon, phuongThuc, dsMonAn);
            if (dsVe == null || dsVe.isEmpty()) {
                throw new Exception("Đặt vé thất bại. Vui lòng thử lại.");
            }
            // Ghi nho co phai ban tai quay khong TRUOC khi xoa co khoi session
            // (can de quyet dinh chuyen sang VNPay hay VietQR o duoi).
            boolean laBanQuay = BanQuayHelper.dangBanQuay(session);
            // Dat ve xong: xoa ghe + mon an khoi session, luu ma hoa don vua tao
            // de trang thanh cong hien thi.
            session.removeAttribute("maSuatChieu");
            session.removeAttribute("gheDaChon");
            session.removeAttribute("monAnDaChon");
            session.removeAttribute("banVeQuay"); // Ket thuc luot ban quay.
            int maHoaDon = dsVe.get(0).getMaHoaDon();
            session.setAttribute("maHoaDonMoi", maHoaDon);
            // Chuyen khoan:
            // - Khach dat ONLINE: sang cong VNPay Sandbox de thanh toan tu dong
            //   (don tu xac nhan khi VNPay bao thanh cong, khong can nhan vien).
            // - Ban ve TAI QUAY: giu trang quet ma VietQR nhu cu (nhan vien
            //   xac nhan da nhan tien roi moi in ve).
            // Tien mat: ve thang trang thanh cong nhu cu.
            if ("CHUYEN_KHOAN".equals(phuongThuc)) {
                if (laBanQuay) {
                    response.sendRedirect(request.getContextPath()
                            + "/cho-chuyen-khoan?maHoaDon=" + maHoaDon);
                } else {
                    response.sendRedirect(request.getContextPath()
                            + "/vnpay-pay?maHoaDon=" + maHoaDon);
                }
            } else {
                response.sendRedirect(request.getContextPath() + "/thanh-cong");
            }
        } catch (Exception e) {
            // Loi (ghe vua bi nguoi khac dat, het han giu...): hien lai
            // trang xac nhan kem thong bao loi.
            request.setAttribute("error", e.getMessage());
            SuatChieu suatChieu = SuatChieuDAO.getById(maSuatChieu);
            if (!XacNhanServlet.napDuLieuXacNhan(request, suatChieu, gheDaChon)) {
                response.sendRedirect(request.getContextPath() + "/movies");
                return;
            }
            request.getRequestDispatcher("/views/xac-nhan.jsp").forward(request, response);
        }
    }
}
