// Servlet xuat danh sach dat ve thanh cong ra file Excel (dang CSV mo bang Excel).
// URL: /admin/hoa-don-export — chi ADMIN.
// Xuat toan bo hoa don (giong bang o /admin/hoa-don).
package controller;

import dao.HoaDonDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.List;
import model.HoaDon;
import utils.AuthHelper;
import utils.CsvUtil;

@WebServlet("/admin/hoa-don-export")
public class HoaDonExportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthHelper.isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        List<HoaDon> dsHoaDon = HoaDonDAO.getAll();
        SimpleDateFormat fmtNgay = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=\"danh-sach-dat-ve.csv\"");

        PrintWriter out = response.getWriter();
        out.print('\uFEFF'); // BOM de Excel hien dung tieng Viet.
        out.println("DANH SÁCH ĐẶT VÉ THÀNH CÔNG");
        out.println("Mã HĐ;Khách hàng;SĐT;Ngày đặt;Số vé;Tổng tiền (VND);Phương thức;Trạng thái");
        for (HoaDon hd : dsHoaDon) {
            out.println(hd.getMaHoaDon() + ";"
                    + CsvUtil.esc(hd.getHoTenKhach()) + ";"
                    + CsvUtil.esc(hd.getSoDienThoaiKhach()) + ";"
                    + (hd.getNgayDat() == null ? "" : fmtNgay.format(hd.getNgayDat())) + ";"
                    + hd.getSoLuongVe() + ";"
                    + CsvUtil.tien(hd.getTongTien()) + ";"
                    + CsvUtil.esc(tenPhuongThuc(hd.getPhuongThucThanhToan())) + ";"
                    + CsvUtil.esc(tenTrangThai(hd.getTrangThaiThanhToan())));
        }
        out.flush();
    }

    // Ten hien thi cua phuong thuc thanh toan (giong bang o hoa-don-list.jsp).
    private String tenPhuongThuc(String pt) {
        if ("TIEN_MAT".equals(pt)) {
            return "Tiền mặt tại quầy";
        }
        if ("CHUYEN_KHOAN".equals(pt)) {
            return "Chuyển khoản";
        }
        return pt == null ? "" : pt;
    }

    // Ten hien thi cua trang thai thanh toan (giong bang o hoa-don-list.jsp).
    private String tenTrangThai(String tt) {
        if ("DA_THANH_TOAN".equals(tt)) {
            return "Đã thanh toán";
        }
        if ("CHO_THANH_TOAN".equals(tt)) {
            return "Chờ thanh toán";
        }
        if ("DA_HUY".equals(tt)) {
            return "Đã hủy";
        }
        if ("THAT_BAI".equals(tt)) {
            return "Thất bại";
        }
        return tt == null ? "" : tt;
    }
}
