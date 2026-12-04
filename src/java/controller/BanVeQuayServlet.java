// Servlet ban ve tai quay (nhan vien ban cho khach vang lai).
// URL: /nhan-vien/ban-ve — chi NHAN_VIEN.
// GET khong co ?maPhim=: buoc 1 — luoi poster cac phim co suat chieu
//   tu hom nay tro di (khach tai quay nhin poster de chon phim,
//   giong trang chu cua khach, khong phai o chon tha trong 1 dropdown).
// GET ?maPhim=: buoc 2 — cac suat chieu sap toi cua phim do
//   (xep theo ngay/gio tang dan, gan nhat len truoc).
// POST: bat co "banVeQuay" roi dua sang man hinh chon ghe nhu khach
// (chon ghe -> chon bap nuoc -> xac nhan -> checkout). Don ban tai quay
// ghi vao tai khoan "Khach vang lai" (xem BanQuayHelper), khach tra
// tien mat tai quay hoac quet ma VietQR tai quay.
package controller;

import dao.PhimDAO;
import dao.SuatChieuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.Phim;
import model.SuatChieu;
import utils.AuthHelper;

@WebServlet("/nhan-vien/ban-ve")
public class BanVeQuayServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isNhanVien(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Mo lai trang ban ve thi xoa co ban quay cu (neu co luot do giua chung).
        request.getSession(false).removeAttribute("banVeQuay");

        // Chi ban suat tu hom nay tro di (suat da qua ngay thi khong ban nua).
        // So sanh theo NGAY (LocalDate), khong so sanh kieu Date co gio:
        // new java.sql.Date(now) van giu gio hien tai (vi du 13:18) nen suat
        // chieu ngay hom nay (luu dang DATE = 00:00) bi coi la "da qua" va
        // bien mat khoi danh sach — do la loi khien Avatar 3 chi hien 1 suat.
        java.time.LocalDate homNay = java.time.LocalDate.now();
        List<SuatChieu> dsSuatTuNay = new ArrayList<>();
        for (SuatChieu s : SuatChieuDAO.getAll()) {
            if (s.getNgayChieu() != null && !s.getNgayChieu().toLocalDate().isBefore(homNay)) {
                dsSuatTuNay.add(s);
            }
        }

        // Buoc 2: da chon phim (?maPhim=) thi hien cac suat chieu sap toi cua phim do.
        int maPhim = parseInt(request.getParameter("maPhim"), 0);
        if (maPhim > 0) {
            Phim phim = PhimDAO.getById(maPhim);
            if (phim == null) {
                response.sendRedirect(request.getContextPath() + "/nhan-vien/ban-ve");
                return;
            }
            List<SuatChieu> dsSuatPhim = new ArrayList<>();
            for (SuatChieu s : dsSuatTuNay) {
                if (s.getMaPhim() == maPhim) {
                    dsSuatPhim.add(s);
                }
            }
            // Suat gan nhat len truoc.
            dsSuatPhim.sort(Comparator.comparing(SuatChieu::getNgayChieu)
                    .thenComparing(SuatChieu::getGioBatDau));
            request.setAttribute("phim", phim);
            request.setAttribute("dsSuat", dsSuatPhim);
            request.getRequestDispatcher("/nhan-vien/ban-ve.jsp").forward(request, response);
            return;
        }

        // Buoc 1: luoi cac phim co suat chieu tu hom nay tro di (bo phim ngung chieu).
        List<Phim> dsPhim = new ArrayList<>();
        Set<Integer> daThem = new HashSet<>();
        for (SuatChieu s : dsSuatTuNay) {
            if (daThem.add(s.getMaPhim())) {
                Phim p = PhimDAO.getById(s.getMaPhim());
                if (p != null && !"NGUNG_CHIEU".equals(p.getTrangThai())) {
                    dsPhim.add(p);
                }
            }
        }
        dsPhim.sort(Comparator.comparing(Phim::getTenPhim));
        request.setAttribute("dsPhim", dsPhim);
        request.getRequestDispatcher("/nhan-vien/ban-ve.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isNhanVien(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int maSuatChieu = parseInt(request.getParameter("maSuatChieu"), 0);
        if (maSuatChieu <= 0 || SuatChieuDAO.getById(maSuatChieu) == null) {
            response.sendRedirect(request.getContextPath() + "/nhan-vien/ban-ve");
            return;
        }

        // Bat co ban quay: luong chon ghe / bap nuoc / xac nhan / checkout
        // sau do se ghi don vao tai khoan Khach vang lai (xem BanQuayHelper).
        HttpSession session = request.getSession();
        session.setAttribute("banVeQuay", true);
        response.sendRedirect(request.getContextPath()
                + "/chon-ghe?maSuatChieu=" + maSuatChieu);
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
