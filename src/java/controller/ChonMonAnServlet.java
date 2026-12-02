// Servlet chon bap nuoc / do an kem (theo anh mau 07 trong file Word).
// URL: /chon-mon-an — YEU CAU DANG NHAP, doc du lieu tu session.
// GET: hien menu mon an + dem nguoc giu ghe.
// POST: luu mon da chon vao session roi chuyen sang xac nhan.
// GET ?boQua=1: bo qua mon an (xoa mon da chon) roi chuyen sang xac nhan.
package controller;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.SuatChieu;
import model.TaiKhoan;
import utils.AuthHelper;
import utils.BanQuayHelper;

@WebServlet("/chon-mon-an")
public class ChonMonAnServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        TaiKhoan user = AuthHelper.getUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Integer maSuatChieu = (Integer) session.getAttribute("maSuatChieu");
        @SuppressWarnings("unchecked")
        List<Integer> gheDaChon =
                (List<Integer>) session.getAttribute("gheDaChon");
        if (maSuatChieu == null || gheDaChon == null || gheDaChon.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/movies");
            return;
        }

        // Bo qua mon an: xoa mon da chon (neu co) roi sang xac nhan.
        if ("1".equals(request.getParameter("boQua"))) {
            session.removeAttribute("monAnDaChon");
            response.sendRedirect(request.getContextPath() + "/xac-nhan");
            return;
        }

        SuatChieu suatChieu = SuatChieuDAO.getById(maSuatChieu);
        if (suatChieu == null) {
            response.sendRedirect(request.getContextPath() + "/movies");
            return;
        }

        // Moc het han THAT cua luot giu ghe de dong ho dem nguoc
        // (giong trang xac nhan; 0 = da het han -> JSP hien 00:00).
        // Ban ve tai quay: hold dung tai khoan Khach vang lai (xem BanQuayHelper),
        // neu khong dong ho se hien 00:00 du hold van con han.
        long hetHanMillis = 0;
        Timestamp hetHan = TamGiuGheDAO.layThoiGianHetHan(
                maSuatChieu, BanQuayHelper.layMaTaiKhoan(session));
        if (hetHan != null) {
            hetHanMillis = hetHan.getTime();
        }

        @SuppressWarnings("unchecked")
        Map<Integer, Integer> daChon =
                (Map<Integer, Integer>) session.getAttribute("monAnDaChon");

        request.setAttribute("suatChieu", suatChieu);
        request.setAttribute("dsMonAn", MonAnDAO.getDangBan());
        request.setAttribute("hetHanMillis", hetHanMillis);
        request.setAttribute("monAnDaChon", daChon);
        request.getRequestDispatcher("/views/chon-mon-an.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (AuthHelper.getUser(session) == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Integer maSuatChieu = (Integer) session.getAttribute("maSuatChieu");
        @SuppressWarnings("unchecked")
        List<Integer> gheDaChon =
                (List<Integer>) session.getAttribute("gheDaChon");
        if (maSuatChieu == null || gheDaChon == null || gheDaChon.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/movies");
            return;
        }

        // Luu mon da chon vao session (gia lay lai tu DB o CheckoutServlet).
        session.setAttribute("monAnDaChon", docMonAn(request));
        response.sendRedirect(request.getContextPath() + "/xac-nhan");
    }

    // Doc cac mon an tu form: ten param "monAn_<maMonAn>", gia tri = so luong.
    // Bo qua param loi dinh dang; kep so luong trong 0..10; chi lay so luong > 0.
    private Map<Integer, Integer> docMonAn(HttpServletRequest request) {
        Map<Integer, Integer> map = new HashMap<>();
        for (String ten : request.getParameterMap().keySet()) {
            if (ten == null || !ten.startsWith("monAn_")) {
                continue;
            }
            try {
                int maMonAn = Integer.parseInt(ten.substring(6));
                int soLuong = Integer.parseInt(request.getParameter(ten).trim());
                if (maMonAn > 0 && soLuong > 0) {
                    map.put(maMonAn, Math.min(soLuong, 10));
                }
            } catch (NumberFormatException e) {
                // Param loi -> bo qua mon nay.
            }
        }
        return map;
    }
}
