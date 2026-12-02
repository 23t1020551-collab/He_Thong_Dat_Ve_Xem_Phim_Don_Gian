// Servlet chon ghe cho 1 suat chieu.
// URL: /chon-ghe?maSuatChieu=... — YEU CAU DANG NHAP.
// GET: hien so do ghe (ghe da ban, ghe dang giu, ghe cua toi).
// POST: giu cac ghe da chon (tam_giu_ghe) roi chuyen sang chon mon an.
package controller;

import dao.GheDAO;
import dao.SuatChieuDAO;
import dao.TamGiuGheDAO;
import dao.VeDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.SuatChieu;
import model.TaiKhoan;
import utils.AuthHelper;
import utils.BanQuayHelper;

@WebServlet("/chon-ghe")
public class ChonGheServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Tai khoan ADMIN khong dat ve: ve trang chu admin.
        if ("ADMIN".equalsIgnoreCase(user.getVaiTro())) {
            response.sendRedirect(request.getContextPath() + "/admin/home");
            return;
        }

        int maSuatChieu = parseInt(request.getParameter("maSuatChieu"), 0);
        SuatChieu suatChieu = maSuatChieu > 0 ? SuatChieuDAO.getById(maSuatChieu) : null;
        if (suatChieu == null) {
            response.sendRedirect(request.getContextPath() + "/movies");
            return;
        }

        // Xoa cac luot giu da het han truoc khi hien so do ghe.
        TamGiuGheDAO.xoaHetHan();

        // Tach ghe dang giu thanh 2 nhom: cua nguoi khac va cua chinh toi.
        // Ban ve tai quay: hold dung tai khoan Khach vang lai (xem BanQuayHelper),
        // neu khong ghe vua giu se hien la "ghe cua nguoi khac" khi quay lai.
        int maTaiKhoanHieuLuc = BanQuayHelper.layMaTaiKhoan(session);
        Map<Integer, Integer> mapGiu = TamGiuGheDAO.layGheDangGiu(maSuatChieu);
        Set<Integer> gheDangGiu = new HashSet<>();
        Set<Integer> gheCuaToi = new HashSet<>();
        for (Map.Entry<Integer, Integer> e : mapGiu.entrySet()) {
            if (e.getValue() != null && e.getValue() == maTaiKhoanHieuLuc) {
                gheCuaToi.add(e.getKey());
            } else {
                gheDangGiu.add(e.getKey());
            }
        }

        request.setAttribute("suatChieu", suatChieu);
        request.setAttribute("dsGhe", GheDAO.getByPhong(suatChieu.getMaPhong()));
        request.setAttribute("gheDaBan", VeDAO.getGheDaBan(maSuatChieu));
        request.setAttribute("gheDangGiu", gheDangGiu);
        request.setAttribute("gheCuaToi", gheCuaToi);
        request.getRequestDispatcher("/views/chon-ghe.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Tai khoan ADMIN khong dat ve: ve trang chu admin.
        if ("ADMIN".equalsIgnoreCase(user.getVaiTro())) {
            response.sendRedirect(request.getContextPath() + "/admin/home");
            return;
        }

        int maSuatChieu = parseInt(request.getParameter("maSuatChieu"), 0);
        String[] gheParams = request.getParameterValues("ghe");
        if (maSuatChieu <= 0 || gheParams == null || gheParams.length == 0) {
            response.sendRedirect(request.getContextPath()
                    + "/chon-ghe?maSuatChieu=" + maSuatChieu);
            return;
        }

        TamGiuGheDAO.xoaHetHan();
        // Ma tai khoan hieu luc cho luot giu ghe nay: ban ve tai quay thi
        // giu ghe cho tai khoan Khach vang lai (xem BanQuayHelper), khong
        // phai tai khoan nhan vien dang dang nhap.
        int maTaiKhoanGiu = BanQuayHelper.layMaTaiKhoan(session);
        // Map giu hien tai: maGhe -> maTaiKhoan dang giu.
        Map<Integer, Integer> mapGiu = TamGiuGheDAO.layGheDangGiu(maSuatChieu);

        List<Integer> gheDaChon = new ArrayList<>();
        for (String s : gheParams) {
            int maGhe = parseInt(s, 0);
            if (maGhe <= 0 || gheDaChon.contains(maGhe)) {
                continue;
            }
            // Bo qua ghe da ban hoac dang bi nguoi khac giu.
            if (VeDAO.daBan(maSuatChieu, maGhe)) {
                continue;
            }
            Integer nguoiGiu = mapGiu.get(maGhe);
            if (nguoiGiu != null && nguoiGiu != maTaiKhoanGiu) {
                continue;
            }
            // Giu ghe cho toi (DAO tu dat thoi_gian_het_han, mac dinh 5 phut).
            TamGiuGheDAO.giuGhe(maSuatChieu, maGhe, maTaiKhoanGiu);
            gheDaChon.add(maGhe);
        }

        // Khong giu duoc ghe nao -> quay lai chon ghe.
        if (gheDaChon.isEmpty()) {
            response.sendRedirect(request.getContextPath()
                    + "/chon-ghe?maSuatChieu=" + maSuatChieu);
            return;
        }

        session.setAttribute("maSuatChieu", maSuatChieu);
        session.setAttribute("gheDaChon", gheDaChon);
        // Sang man hinh chon bap nuoc (co the Bo qua de sang xac nhan ngay).
        response.sendRedirect(request.getContextPath() + "/chon-mon-an");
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
