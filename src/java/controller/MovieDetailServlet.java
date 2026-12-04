// Servlet chi tiet 1 phim + danh sach suat chieu cua phim do.
// URL: /movie-detail?id=... — trang nay KHONG yeu cau dang nhap.
// Them ?ngay=yyyy-MM-dd de loc suat chieu theo ngay (nut ngay o muc LICH CHIEU).
package controller;

import dao.DanhGiaDAO;
import dao.PhimDAO;
import dao.SuatChieuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import model.Phim;
import model.SuatChieu;
import utils.AuthHelper;

@WebServlet("/movie-detail")
public class MovieDetailServlet extends HttpServlet {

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

        // Doc id, sai dinh dang hoac thieu -> ve trang danh sach phim.
        int id = parseInt(request.getParameter("id"), 0);
        if (id <= 0) {
            response.sendRedirect(request.getContextPath() + "/movies");
            return;
        }

        Phim movie = PhimDAO.getById(id);
        if (movie == null) {
            response.sendRedirect(request.getContextPath() + "/movies");
            return;
        }

        // Loc suat chieu theo ngay neu co ?ngay= (khong co thi hien tat ca).
        Date ngayChon = parseDate(request.getParameter("ngay"));
        List<SuatChieu> tatCa = SuatChieuDAO.getByPhim(id);
        List<SuatChieu> suatChieu = new ArrayList<>();
        for (SuatChieu s : tatCa) {
            if (ngayChon == null || ngayChon.equals(s.getNgayChieu())) {
                suatChieu.add(s);
            }
        }

        request.setAttribute("movie", movie);
        request.setAttribute("suatChieu", suatChieu);
        request.setAttribute("dsNgay", SuatChieuDAO.getNgayChieu(id, 0));
        request.setAttribute("ngayChon", ngayChon);
        // Danh gia phim: danh sach + diem trung binh + so luot danh gia.
        request.setAttribute("dsDanhGia", DanhGiaDAO.getByPhim(id));
        double[] diem = DanhGiaDAO.getDiemTrungBinh(id);
        request.setAttribute("diemTrungBinh", diem[0]);
        request.setAttribute("soLuotDanhGia", (int) diem[1]);
        request.getRequestDispatcher("/views/movie-detail.jsp").forward(request, response);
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

    // Doc ngay dang yyyy-MM-dd, sai dinh dang thi tra null (hien tat ca suat).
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
}
