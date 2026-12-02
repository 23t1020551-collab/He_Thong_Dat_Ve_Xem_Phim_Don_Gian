// Servlet trang chu + danh sach phim (co tim kiem / loc theo the loai).
// URL: "/movies" — trang nay KHONG yeu cau dang nhap.
// Them thanh dat ve nhanh: chon rap -> phim -> ngay -> suat chieu -> Dat ve.
// CHU Y: KHONG map "/" o day. Map "/" se bien servlet nay thanh
// "default servlet" cua Tomcat, no se nuot het moi request khong trung
// servlet nao khac — ke ca file tinh /css/cinema.css — roi tra ve trang
// chu thay cho file CSS, lam mat het mau giao dien. Duong dan goc "/"
// da co index.jsp (welcome-file) chuyen huong sang /movies.
package controller;

import dao.PhimDAO;
import dao.RapChieuDAO;
import dao.SuatChieuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.util.List;
import model.Phim;
import model.SuatChieu;
import utils.AuthHelper;

@WebServlet("/movies")
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Nhan vien mo trang khach thi ket thuc luot ban quay dang do
        // (neu bo giua chung thi don dat ca nhan sau do khong bi ghi
        // nham vao tai khoan Khach vang lai).
        jakarta.servlet.http.HttpSession session = request.getSession(false);
        if (AuthHelper.isNhanVien(session)) {
            session.removeAttribute("banVeQuay");
        }

        // --- Thanh dat ve nhanh: chon rap -> phim -> ngay -> suat chieu -> Dat ve. ---
        // 4 o loc cheo nhau: chon o nao truoc cung duoc, cac o con lai tu hep theo.
        int maRap = parseInt(request.getParameter("maRap"), 0);
        int maPhim = parseInt(request.getParameter("maPhim"), 0);
        int maSuatChieu = parseInt(request.getParameter("maSuatChieu"), 0);
        Date ngay = parseDate(request.getParameter("ngay"));

        // Bam nut "Dat ve": co suat chieu thi sang trang chon ghe.
        if (request.getParameter("datVe") != null) {
            SuatChieu suat = maSuatChieu > 0 ? SuatChieuDAO.getById(maSuatChieu) : null;
            if (suat != null) {
                response.sendRedirect(request.getContextPath()
                        + "/chon-ghe?maSuatChieu=" + maSuatChieu);
                return;
            }
            request.setAttribute("thongBao", "Vui lòng chọn suất chiếu trước khi đặt vé.");
        }

        // Nap danh sach cho tung o chon, loc dan theo lua chon truoc do.
        // Neu 1 lua chon khong con hop le sau khi doi o khac thi bo chon do.
        List<Phim> dsPhimNhanh = PhimDAO.getCoSuatChieu(maRap, ngay);
        if (maPhim > 0 && !coPhim(dsPhimNhanh, maPhim)) {
            maPhim = 0;
            ngay = null;
            maSuatChieu = 0;
            dsPhimNhanh = PhimDAO.getCoSuatChieu(maRap, ngay);
        }
        List<Date> dsNgay = SuatChieuDAO.getNgayChieu(maPhim, maRap);
        if (ngay != null && !dsNgay.contains(ngay)) {
            ngay = null;
            maSuatChieu = 0;
            dsNgay = SuatChieuDAO.getNgayChieu(maPhim, maRap);
        }
        List<SuatChieu> dsSuat = SuatChieuDAO.getTheoLuaChon(maPhim, maRap, ngay);
        if (maSuatChieu > 0 && !coSuat(dsSuat, maSuatChieu)) {
            maSuatChieu = 0;
        }

        request.setAttribute("dsRap", RapChieuDAO.getAll());
        request.setAttribute("dsPhimNhanh", dsPhimNhanh);
        request.setAttribute("dsNgay", dsNgay);
        request.setAttribute("dsSuat", dsSuat);
        request.setAttribute("rapChon", maRap);
        request.setAttribute("maPhimChon", maPhim);
        request.setAttribute("ngayChon", ngay);
        request.setAttribute("suatChon", maSuatChieu);

        // --- Luoi phim ben duoi: tim kiem / loc theo the loai (nhu cu). ---
        // Tu khoa tim kiem (?q=...) va the loai loc (?theLoai=...).
        String tuKhoa = request.getParameter("q");
        String theLoai = request.getParameter("theLoai");

        boolean rongTuKhoa = tuKhoa == null || tuKhoa.trim().isEmpty();
        boolean rongTheLoai = theLoai == null || theLoai.trim().isEmpty();

        // Ca 2 rong -> lay tat ca phim dang hien thi; nguoc lai tim kiem/loc.
        // Truyen "" thay vi null cho tham so rong de DAO khong phai chong null.
        List<Phim> dsPhim;
        if (rongTuKhoa && rongTheLoai) {
            dsPhim = PhimDAO.getAllHienThi();
        } else {
            dsPhim = PhimDAO.timKiem(rongTuKhoa ? "" : tuKhoa.trim(),
                    rongTheLoai ? "" : theLoai);
        }

        request.setAttribute("dsPhim", dsPhim);
        request.setAttribute("tuKhoa", tuKhoa == null ? "" : tuKhoa.trim());
        request.setAttribute("theLoaiChon", theLoai == null ? "" : theLoai);
        request.setAttribute("dsTheLoai", PhimDAO.getTheLoai());
        request.getRequestDispatcher("/views/home.jsp").forward(request, response);
    }

    // Doc so nguyen tu request, sai dinh dang thi tra gia tri mac dinh.
    private int parseInt(String s, int macDinh) {
        try {
            return s == null ? macDinh : Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return macDinh;
        }
    }

    // Doc ngay dang yyyy-MM-dd tu request, sai dinh dang thi tra null.
    private Date parseDate(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        try {
            return Date.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    // Kiem tra phim co trong danh sach lua chon khong (de bo lua chon lech).
    private boolean coPhim(List<Phim> ds, int maPhim) {
        for (Phim p : ds) {
            if (p.getMaPhim() == maPhim) {
                return true;
            }
        }
        return false;
    }

    // Kiem tra suat chieu co trong danh sach lua chon khong (de bo lua chon lech).
    private boolean coSuat(List<SuatChieu> ds, int maSuatChieu) {
        for (SuatChieu s : ds) {
            if (s.getMaSuatChieu() == maSuatChieu) {
                return true;
            }
        }
        return false;
    }
}
