// Servlet xac nhan dat ve: hien thi tom tat suat chieu + ghe da chon + tong tien
// va thoi gian con lai cua luot giu ghe (dem nguoc o JSP).
// URL: /xac-nhan — YEU CAU DANG NHAP, doc du lieu tu session.
package controller;

import dao.GheDAO;
import dao.MonAnDAO;
import dao.SuatChieuDAO;
import dao.TamGiuGheDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.Ghe;
import model.MonAn;
import model.SuatChieu;
import model.TaiKhoan;
import service.BookingService;
import utils.AuthHelper;
import utils.BanQuayHelper;

@WebServlet("/xac-nhan")
public class XacNhanServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (AuthHelper.getUser(session) == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Integer maSuatChieu = (Integer) session.getAttribute("maSuatChieu");
        @SuppressWarnings("unchecked")
        List<Integer> gheDaChon = (List<Integer>) session.getAttribute("gheDaChon");
        if (maSuatChieu == null || gheDaChon == null || gheDaChon.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/movies");
            return;
        }

        SuatChieu suatChieu = SuatChieuDAO.getById(maSuatChieu);
        if (suatChieu == null) {
            response.sendRedirect(request.getContextPath() + "/movies");
            return;
        }

        napDuLieuXacNhan(request, suatChieu, gheDaChon);
        request.getRequestDispatcher("/views/xac-nhan.jsp").forward(request, response);
    }

    // Nap du lieu chung cho trang xac nhan (dung lai o CheckoutServlet khi
    // thanh toan loi va can hien lai trang xac nhan kem thong bao loi).
    // Tra ve false neu khong nap duoc (suat chieu khong ton tai).
    static boolean napDuLieuXacNhan(HttpServletRequest request,
            SuatChieu suatChieu, List<Integer> gheDaChon) {
        if (suatChieu == null || gheDaChon == null || gheDaChon.isEmpty()) {
            return false;
        }

        // Chi giu lai cac ghe da chon, giu nguyen thu tu so do ghe cua phong.
        Set<Integer> setChon = new HashSet<>(gheDaChon);
        List<Ghe> dsGhe = new ArrayList<>();
        for (Ghe g : GheDAO.getByPhong(suatChieu.getMaPhong())) {
            if (setChon.contains(g.getMaGhe())) {
                dsGhe.add(g);
            }
        }

        // Tong tien = cong gia tung ghe theo loai (THUONG/VIP/DOI).
        double tongTien = 0;
        for (Ghe g : dsGhe) {
            tongTien += BookingService.tinhGiaVe(suatChieu.getGiaVe(), g.getLoaiGhe());
        }

        // Moc het han THAT cua luot giu ghe, lay tu bang tam_giu_ghe,
        // de dong ho dem nguoc hien dung thoi gian con lai (ke ca khi F5).
        // Neu khong con hold hop le (da het han) thi hetHanMillis = 0,
        // JSP se hien 00:00 va khoa nut xac nhan; checkout cung se bao loi
        // o BookingService.datVe.
        long hetHanMillis = 0;
        HttpSession session = request.getSession(false);
        TaiKhoan user = AuthHelper.getUser(session);
        if (user != null) {
            // Ban ve tai quay: hold dang dung tai khoan Khach vang lai (xem BanQuayHelper).
            Timestamp hetHan = TamGiuGheDAO.layThoiGianHetHan(
                    suatChieu.getMaSuatChieu(), BanQuayHelper.layMaTaiKhoan(session));
            if (hetHan != null) {
                hetHanMillis = hetHan.getTime();
            }
        }

        request.setAttribute("suatChieu", suatChieu);
        request.setAttribute("dsGhe", dsGhe);
        request.setAttribute("tongTien", tongTien);
        request.setAttribute("hetHanMillis", hetHanMillis);
        // Mon an da chon o man hinh chon mon an (luu trong session):
        // tinh tien mon an de hien tom tat o trang xac nhan.
        // (Menu dsMonAn van nap de JSP doi ten mon theo id.)
        List<MonAn> dsMonAn = MonAnDAO.getDangBan();
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> monAnDaChon = request.getSession(false) == null ? null
                : (Map<Integer, Integer>) request.getSession(false).getAttribute("monAnDaChon");
        double tienMonAn = 0;
        if (monAnDaChon != null && !monAnDaChon.isEmpty()) {
            for (MonAn m : dsMonAn) {
                Integer sl = monAnDaChon.get(m.getMaMonAn());
                if (sl != null && sl > 0) {
                    tienMonAn += m.getGia() * sl;
                }
            }
        }
        request.setAttribute("dsMonAn", dsMonAn);
        request.setAttribute("monAnDaChon", monAnDaChon);
        request.setAttribute("tienMonAn", tienMonAn);
        return true;
    }
}
