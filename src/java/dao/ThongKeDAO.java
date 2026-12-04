// DAO thong ke doanh thu (admin): tong hop, theo tung phim va tong suat chieu.
// - Doanh thu / hoa don loc ngay theo hoa_don.ngay_dat (hoa_don CO cot ngay_dat that).
//   "Tong doanh thu" la tong tien hoa don (gom ca tien bap nuoc neu co), khong
//   phai chi tien ve — giong bang hoa don; bang theo phim thi chi tinh tien ve.
// - Loc phim (maPhim) / phong (maPhong): 0 nghia la tat ca.
// - Tong suat chieu dem theo ngay_chieu cua suat (khong theo ngay_dat hoa don).
package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.DoanhThuTheoPhim;
import model.DoanhThuTheoSuat;
import model.GheTrongSuatChieu;
import model.ThongKeTong;
import utils.DBContext;

public class ThongKeDAO {

    // Tong doanh thu / so ve / so hoa don / tong suat chieu theo bo loc.
    // Chi tinh hoa don DA_THANH_TOAN.
    public static ThongKeTong getTong(Date tuNgay, Date denNgay, int maPhim, int maPhong) {
        ThongKeTong tk = new ThongKeTong();

        // Dieu kien loc ngay (tren hoa_don.ngay_dat) dung chung.
        String dkNgay = "";
        if (tuNgay != null) {
            dkNgay += " AND DATE(h.ngay_dat) >= ?";
        }
        if (denNgay != null) {
            dkNgay += " AND DATE(h.ngay_dat) <= ?";
        }
        // Dieu kien loc phim/phong: hoa don phai co it nhat 1 ve thuoc
        // phim/phong do (chi them khi co chon loc).
        String dkLoc = "";
        if (maPhim > 0) {
            dkLoc += " AND EXISTS (SELECT 1 FROM ve v JOIN suat_chieu s"
                    + " ON v.ma_suat_chieu = s.ma_suat_chieu"
                    + " WHERE v.ma_hoa_don = h.ma_hoa_don AND s.ma_phim = ?)";
        }
        if (maPhong > 0) {
            dkLoc += " AND EXISTS (SELECT 1 FROM ve v JOIN suat_chieu s"
                    + " ON v.ma_suat_chieu = s.ma_suat_chieu"
                    + " WHERE v.ma_hoa_don = h.ma_hoa_don AND s.ma_phong = ?)";
        }

        // Tong doanh thu + so hoa don (tong tien hoa don, gom ca tien mon an).
        String sqlHd = "SELECT IFNULL(SUM(h.tong_tien), 0) AS tong_doanh_thu, "
                + "COUNT(*) AS tong_hoa_don FROM hoa_don h "
                + "WHERE h.trang_thai_thanh_toan = 'DA_THANH_TOAN'" + dkLoc + dkNgay;
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlHd)) {
            int idx = setLocParams(ps, 1, maPhim, maPhong);
            setNgayParams(ps, idx, tuNgay, denNgay);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tk.setTongDoanhThu(rs.getDouble("tong_doanh_thu"));
                    tk.setTongHoaDon(rs.getInt("tong_hoa_don"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Tong so ve thuoc phim/phong da loc trong khoang ngay.
        String dkVe = "";
        if (maPhim > 0) {
            dkVe += " AND s.ma_phim = ?";
        }
        if (maPhong > 0) {
            dkVe += " AND s.ma_phong = ?";
        }
        String sqlVe = "SELECT COUNT(*) AS tong_ve FROM ve v "
                + "JOIN hoa_don h ON v.ma_hoa_don = h.ma_hoa_don "
                + "JOIN suat_chieu s ON v.ma_suat_chieu = s.ma_suat_chieu "
                + "WHERE h.trang_thai_thanh_toan = 'DA_THANH_TOAN'"
                + dkVe + dkNgay;
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlVe)) {
            int idx = setLocParams(ps, 1, maPhim, maPhong);
            setNgayParams(ps, idx, tuNgay, denNgay);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tk.setTongVe(rs.getInt("tong_ve"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        tk.setTongSuatChieu(getTongSuatChieu(tuNgay, denNgay, maPhim, maPhong));
        return tk;
    }

    // Dem tong so suat chieu trong khoang ngay (theo ngay_chieu cua suat),
    // co loc theo phim / phong khi chon.
    public static int getTongSuatChieu(Date tuNgay, Date denNgay, int maPhim, int maPhong) {
        String sql = "SELECT COUNT(*) AS tong_suat FROM suat_chieu WHERE 1 = 1";
        if (tuNgay != null) {
            sql += " AND ngay_chieu >= ?";
        }
        if (denNgay != null) {
            sql += " AND ngay_chieu <= ?";
        }
        if (maPhim > 0) {
            sql += " AND ma_phim = ?";
        }
        if (maPhong > 0) {
            sql += " AND ma_phong = ?";
        }
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            if (tuNgay != null) {
                ps.setDate(idx++, tuNgay);
            }
            if (denNgay != null) {
                ps.setDate(idx++, denNgay);
            }
            if (maPhim > 0) {
                ps.setInt(idx++, maPhim);
            }
            if (maPhong > 0) {
                ps.setInt(idx++, maPhong);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("tong_suat");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Doanh thu + so ve theo tung phim trong khoang ngay (chi tinh tien ve).
    // Phim chua co ve nao van hien (so_ve = 0, doanh_thu = 0).
    public static List<DoanhThuTheoPhim> getTheoPhim(Date tuNgay, Date denNgay,
                                                     int maPhim, int maPhong) {
        List<DoanhThuTheoPhim> list = new ArrayList<>();

        // Loc phong dat o ON cua LEFT JOIN de phim khong co suat o phong do
        // van hien voi so 0 (dat o WHERE se loai het phim do).
        String joinSuat = "LEFT JOIN suat_chieu s ON p.ma_phim = s.ma_phim";
        if (maPhong > 0) {
            joinSuat += " AND s.ma_phong = ?";
        }
        // Loc phim o WHERE (chi them khi co chon).
        String dkPhim = "";
        if (maPhim > 0) {
            dkPhim += " AND p.ma_phim = ?";
        }

        // Phim chua co hoa don (h.ma_hoa_don IS NULL) phai luon hien,
        // khong bi dieu kien ngay loai bo.
        String dkNgay = "";
        if (tuNgay != null) {
            dkNgay += " AND (h.ma_hoa_don IS NULL OR DATE(h.ngay_dat) >= ?)";
        }
        if (denNgay != null) {
            dkNgay += " AND (h.ma_hoa_don IS NULL OR DATE(h.ngay_dat) <= ?)";
        }

        String sql = "SELECT p.ma_phim, p.ten_phim, "
                + "COUNT(v.ma_ve) AS so_ve, "
                + "IFNULL(SUM(v.gia_ve), 0) AS doanh_thu "
                + "FROM phim p "
                + joinSuat + " "
                + "LEFT JOIN ve v ON s.ma_suat_chieu = v.ma_suat_chieu "
                + "LEFT JOIN hoa_don h ON v.ma_hoa_don = h.ma_hoa_don "
                + "WHERE (h.ma_hoa_don IS NULL "
                + "OR h.trang_thai_thanh_toan = 'DA_THANH_TOAN')"
                + dkPhim + dkNgay
                + " GROUP BY p.ma_phim, p.ten_phim ORDER BY doanh_thu DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Thu tu tham so theo thu tu xuat hien trong SQL: maPhong, maPhim, ngay.
            int idx = 1;
            if (maPhong > 0) {
                ps.setInt(idx++, maPhong);
            }
            if (maPhim > 0) {
                ps.setInt(idx++, maPhim);
            }
            setNgayParams(ps, idx, tuNgay, denNgay);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DoanhThuTheoPhim d = new DoanhThuTheoPhim();
                    d.setMaPhim(rs.getInt("ma_phim"));
                    d.setTenPhim(rs.getString("ten_phim"));
                    d.setSoVe(rs.getInt("so_ve"));
                    d.setDoanhThu(rs.getDouble("doanh_thu"));
                    list.add(d);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Ghe trong theo tung suat chieu (loc theo ngay chieu / phim / phong).
    // tongGhe = so ghe cua phong; daBan = so ve DA THANH TOAN cua suat.
    // Ghe dang giu tam 5 phut (tam_giu_ghe) CHUA tinh la da ban.
    // Chu y: JOIN ghe x ve se nhan so dong (40 ghe x 5 ve = 200 dong) nen
    // phai dem COUNT(DISTINCT ...) thi tongGhe / daBan moi dung.
    public static List<GheTrongSuatChieu> getGheTrongTheoSuat(
            Date tuNgay, Date denNgay, int maPhim, int maPhong) {
        List<GheTrongSuatChieu> list = new ArrayList<>();

        String dk = "";
        if (tuNgay != null) {
            dk += " AND s.ngay_chieu >= ?";
        }
        if (denNgay != null) {
            dk += " AND s.ngay_chieu <= ?";
        }
        if (maPhim > 0) {
            dk += " AND s.ma_phim = ?";
        }
        if (maPhong > 0) {
            dk += " AND s.ma_phong = ?";
        }

        String sql = "SELECT s.ma_suat_chieu, p.ten_phim, s.ngay_chieu, "
                + "s.gio_bat_dau, pc.ten_phong, r.ten_rap, "
                + "COUNT(DISTINCT g.ma_ghe) AS tong_ghe, "
                + "COUNT(DISTINCT v.ma_ve) AS da_ban "
                + "FROM suat_chieu s "
                + "JOIN phim p ON s.ma_phim = p.ma_phim "
                + "JOIN phong_chieu pc ON s.ma_phong = pc.ma_phong "
                + "JOIN rap_chieu r ON pc.ma_rap = r.ma_rap "
                + "JOIN ghe g ON g.ma_phong = s.ma_phong "
                + "LEFT JOIN ve v ON v.ma_suat_chieu = s.ma_suat_chieu "
                + "AND v.ma_hoa_don IN (SELECT ma_hoa_don FROM hoa_don "
                + "WHERE trang_thai_thanh_toan = 'DA_THANH_TOAN') "
                + "WHERE 1 = 1" + dk
                + " GROUP BY s.ma_suat_chieu, p.ten_phim, s.ngay_chieu, "
                + "s.gio_bat_dau, pc.ten_phong, r.ten_rap "
                + "ORDER BY s.ngay_chieu, s.gio_bat_dau";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Thu tu tham so theo thu tu xuat hien trong SQL: ngay, phim, phong.
            int idx = 1;
            if (tuNgay != null) {
                ps.setDate(idx++, tuNgay);
            }
            if (denNgay != null) {
                ps.setDate(idx++, denNgay);
            }
            if (maPhim > 0) {
                ps.setInt(idx++, maPhim);
            }
            if (maPhong > 0) {
                ps.setInt(idx++, maPhong);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    GheTrongSuatChieu g = new GheTrongSuatChieu();
                    g.setMaSuatChieu(rs.getInt("ma_suat_chieu"));
                    g.setTenPhim(rs.getString("ten_phim"));
                    g.setNgayChieu(rs.getDate("ngay_chieu"));
                    g.setGioBatDau(rs.getTime("gio_bat_dau"));
                    g.setTenPhong(rs.getString("ten_phong"));
                    g.setTenRap(rs.getString("ten_rap"));
                    g.setTongGhe(rs.getInt("tong_ghe"));
                    g.setDaBan(rs.getInt("da_ban"));
                    g.setConTrong(g.getTongGhe() - g.getDaBan());
                    list.add(g);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Doanh so theo tung suat chieu (chi tinh tien ve, chi ve DA THANH TOAN).
    // Suat chua ban ve nao van hien voi soVe = 0, doanhThu = 0 (nho LEFT JOIN).
    public static List<DoanhThuTheoSuat> getDoanhThuTheoSuat(
            Date tuNgay, Date denNgay, int maPhim, int maPhong) {
        List<DoanhThuTheoSuat> list = new ArrayList<>();

        String dk = "";
        if (tuNgay != null) {
            dk += " AND s.ngay_chieu >= ?";
        }
        if (denNgay != null) {
            dk += " AND s.ngay_chieu <= ?";
        }
        if (maPhim > 0) {
            dk += " AND s.ma_phim = ?";
        }
        if (maPhong > 0) {
            dk += " AND s.ma_phong = ?";
        }

        String sql = "SELECT s.ma_suat_chieu, p.ten_phim, s.ngay_chieu, "
                + "s.gio_bat_dau, pc.ten_phong, r.ten_rap, "
                + "COUNT(v.ma_ve) AS so_ve, "
                + "IFNULL(SUM(v.gia_ve), 0) AS doanh_thu "
                + "FROM suat_chieu s "
                + "JOIN phim p ON s.ma_phim = p.ma_phim "
                + "JOIN phong_chieu pc ON s.ma_phong = pc.ma_phong "
                + "JOIN rap_chieu r ON pc.ma_rap = r.ma_rap "
                + "LEFT JOIN ve v ON v.ma_suat_chieu = s.ma_suat_chieu "
                + "AND v.ma_hoa_don IN (SELECT ma_hoa_don FROM hoa_don "
                + "WHERE trang_thai_thanh_toan = 'DA_THANH_TOAN') "
                + "WHERE 1 = 1" + dk
                + " GROUP BY s.ma_suat_chieu, p.ten_phim, s.ngay_chieu, "
                + "s.gio_bat_dau, pc.ten_phong, r.ten_rap "
                + "ORDER BY s.ngay_chieu, s.gio_bat_dau";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            if (tuNgay != null) {
                ps.setDate(idx++, tuNgay);
            }
            if (denNgay != null) {
                ps.setDate(idx++, denNgay);
            }
            if (maPhim > 0) {
                ps.setInt(idx++, maPhim);
            }
            if (maPhong > 0) {
                ps.setInt(idx++, maPhong);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DoanhThuTheoSuat d = new DoanhThuTheoSuat();
                    d.setMaSuatChieu(rs.getInt("ma_suat_chieu"));
                    d.setTenPhim(rs.getString("ten_phim"));
                    d.setNgayChieu(rs.getDate("ngay_chieu"));
                    d.setGioBatDau(rs.getTime("gio_bat_dau"));
                    d.setTenPhong(rs.getString("ten_phong"));
                    d.setTenRap(rs.getString("ten_rap"));
                    d.setSoVe(rs.getInt("so_ve"));
                    d.setDoanhThu(rs.getDouble("doanh_thu"));
                    list.add(d);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Gan tham so loc phim/phong (chi nhung loc > 0), tra vi tri tiep theo.
    private static int setLocParams(PreparedStatement ps, int batDau,
                                    int maPhim, int maPhong) throws SQLException {
        int i = batDau;
        if (maPhim > 0) {
            ps.setInt(i++, maPhim);
        }
        if (maPhong > 0) {
            ps.setInt(i++, maPhong);
        }
        return i;
    }

    // Gan tham so ngay (tuNgay/denNgay) vao PreparedStatement,
    // bat dau tu vi tri batDau, chi gan nhung ngay khong null.
    private static void setNgayParams(PreparedStatement ps, int batDau,
                               Date tuNgay, Date denNgay) throws SQLException {
        int i = batDau;
        if (tuNgay != null) {
            ps.setDate(i++, tuNgay);
        }
        if (denNgay != null) {
            ps.setDate(i++, denNgay);
        }
    }
}
