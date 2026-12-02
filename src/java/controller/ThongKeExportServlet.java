// Servlet xuat thong ke doanh thu ra file Excel (dang CSV mo bang Excel).
// URL: /admin/thong-ke-export?tuNgay=...&denNgay=...&maPhim=...&maPhong=... — chi ADMIN.
// Dung dung bo loc nhu trang thong ke (xem ThongKeServlet).
package controller;

import dao.PhimDAO;
import dao.PhongChieuDAO;
import dao.ThongKeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.util.List;
import model.DoanhThuTheoPhim;
import model.PhongChieu;
import model.Phim;
import model.ThongKeTong;
import utils.AuthHelper;
import utils.CsvUtil;

@WebServlet("/admin/thong-ke-export")
public class ThongKeExportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Date tuNgay = parseDate(request.getParameter("tuNgay"));
        Date denNgay = parseDate(request.getParameter("denNgay"));
        int maPhim = parseInt(request.getParameter("maPhim"), 0);
        int maPhong = parseInt(request.getParameter("maPhong"), 0);

        ThongKeTong tong = ThongKeDAO.getTong(tuNgay, denNgay, maPhim, maPhong);
        List<DoanhThuTheoPhim> chiTiet =
                ThongKeDAO.getTheoPhim(tuNgay, denNgay, maPhim, maPhong);

        // Ten phim / phong de ghi vao file (0 = tat ca).
        String tenPhim = "Tất cả";
        if (maPhim > 0) {
            Phim p = PhimDAO.getById(maPhim);
            if (p != null) {
                tenPhim = p.getTenPhim();
            }
        }
        String tenPhong = "Tất cả";
        if (maPhong > 0) {
            PhongChieu ph = PhongChieuDAO.getById(maPhong);
            if (ph != null) {
                tenPhong = ph.getTenPhong() + " - " + ph.getTenRap();
            }
        }

        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"thong-ke-doanh-thu.csv\"");

        PrintWriter out = response.getWriter();
        out.print('\uFEFF'); // BOM de Excel hien dung tieng Viet.
        out.println("THỐNG KÊ DOANH THU");
        out.println("Từ ngày;" + (tuNgay == null ? "" : tuNgay.toString())
                + ";Đến ngày;" + (denNgay == null ? "" : denNgay.toString())
                + ";Phim;" + CsvUtil.esc(tenPhim)
                + ";Phòng chiếu;" + CsvUtil.esc(tenPhong));
        out.println();
        out.println("Tổng doanh thu (VND);" + CsvUtil.tien(tong.getTongDoanhThu())
                + ";Tổng số vé bán;" + tong.getTongVe()
                + ";Tổng suất chiếu;" + tong.getTongSuatChieu()
                + ";Tổng số hóa đơn;" + tong.getTongHoaDon());
        out.println();
        out.println("STT;Phim;Số vé;Doanh thu (VND)");
        int stt = 0;
        double tongTienVe = 0;
        for (DoanhThuTheoPhim d : chiTiet) {
            out.println((++stt) + ";" + CsvUtil.esc(d.getTenPhim())
                    + ";" + d.getSoVe() + ";" + CsvUtil.tien(d.getDoanhThu()));
            tongTienVe += d.getDoanhThu();
        }
        out.println("Tổng cộng;;" + tong.getTongVe() + ";" + CsvUtil.tien(tongTienVe));
        out.flush();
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

    // Parse ngay dang yyyy-MM-dd, loi thi tra null (nghia la khong loc).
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
