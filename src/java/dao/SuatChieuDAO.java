// DAO cho bang suat_chieu: xem suat chieu cua phim, CRUD (admin).
// LUU Y: khong loc theo ngay vi suat chieu mau (20/11/2026) da qua
// so voi ngay hien tai, loc ngay se lam trang chi tiet phim trong rong.
package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.SuatChieu;
import utils.DBContext;

public class SuatChieuDAO {

    // Map 1 dong ResultSet (da JOIN phim/phong/rap) sang model SuatChieu.
    private static SuatChieu map(ResultSet rs) throws SQLException {
        SuatChieu s = new SuatChieu();
        s.setMaSuatChieu(rs.getInt("ma_suat_chieu"));
        s.setMaPhim(rs.getInt("ma_phim"));
        s.setMaPhong(rs.getInt("ma_phong"));
        s.setNgayChieu(rs.getDate("ngay_chieu"));
        s.setGioBatDau(rs.getTime("gio_bat_dau"));
        s.setGioKetThuc(rs.getTime("gio_ket_thuc"));
        s.setGiaVe(rs.getDouble("gia_ve"));
        s.setTenPhim(rs.getString("ten_phim"));
        s.setTenPhong(rs.getString("ten_phong"));
        s.setTenRap(rs.getString("ten_rap"));
        s.setDiaChi(rs.getString("dia_chi"));
        return s;
    }

    // Cau JOIN chung lay ten phim/phong/rap de hien thi.
    private static final String JOIN =
            "FROM suat_chieu s "
            + "JOIN phim p ON s.ma_phim = p.ma_phim "
            + "JOIN phong_chieu pc ON s.ma_phong = pc.ma_phong "
            + "JOIN rap_chieu r ON pc.ma_rap = r.ma_rap ";

    // Lay cac suat chieu cua 1 phim, sap xep theo ngay + rap + gio
    // (de trang chi tiet nhom suat theo ngay roi theo rap).
    public static List<SuatChieu> getByPhim(int maPhim) {
        List<SuatChieu> list = new ArrayList<>();
        String sql = "SELECT s.*, p.ten_phim, pc.ten_phong, r.ten_rap, r.dia_chi " + JOIN
                + "WHERE s.ma_phim = ? ORDER BY s.ngay_chieu, r.ten_rap, s.gio_bat_dau";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lay cac ngay co suat chieu (de chon o thanh dat ve nhanh).
    // maPhim = 0: lay ngay cua moi phim; maRap = 0: lay o moi rap. Tra ngay tang dan.
    public static List<Date> getNgayChieu(int maPhim, int maRap) {
        List<Date> list = new ArrayList<>();
        String sql = "SELECT DISTINCT s.ngay_chieu FROM suat_chieu s "
                + "JOIN phong_chieu pc ON s.ma_phong = pc.ma_phong "
                + "WHERE (0 = ? OR s.ma_phim = ?) AND (0 = ? OR pc.ma_rap = ?) "
                + "ORDER BY s.ngay_chieu";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhim);
            ps.setInt(2, maPhim);
            ps.setInt(3, maRap);
            ps.setInt(4, maRap);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getDate("ngay_chieu"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lay cac suat chieu theo lua chon o thanh dat ve nhanh: phim + rap + ngay.
    // maPhim = 0: lay cua moi phim; maRap = 0: lay o moi rap; ngay = null: lay moi ngay.
    // Sap xep theo gio bat dau.
    public static List<SuatChieu> getTheoLuaChon(int maPhim, int maRap, Date ngay) {
        List<SuatChieu> list = new ArrayList<>();
        String sql = "SELECT s.*, p.ten_phim, pc.ten_phong, r.ten_rap, r.dia_chi " + JOIN
                + "WHERE (0 = ? OR s.ma_phim = ?) AND (0 = ? OR pc.ma_rap = ?) ";
        if (ngay != null) {
            sql += "AND s.ngay_chieu = ? ";
        }
        sql += "ORDER BY s.gio_bat_dau";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = 1;
            ps.setInt(i++, maPhim);
            ps.setInt(i++, maPhim);
            ps.setInt(i++, maRap);
            ps.setInt(i++, maRap);
            if (ngay != null) {
                ps.setDate(i++, ngay);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lay 1 suat chieu theo ma. Tra null neu khong co.
    public static SuatChieu getById(int maSuatChieu) {
        String sql = "SELECT s.*, p.ten_phim, pc.ten_phong, r.ten_rap, r.dia_chi " + JOIN
                + "WHERE s.ma_suat_chieu = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuatChieu);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Lay tat ca suat chieu cho admin, moi nhat len truoc.
    public static List<SuatChieu> getAll() {
        List<SuatChieu> list = new ArrayList<>();
        String sql = "SELECT s.*, p.ten_phim, pc.ten_phong, r.ten_rap, r.dia_chi " + JOIN
                + "ORDER BY s.ngay_chieu DESC, s.gio_bat_dau DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Them suat chieu moi (admin).
    public static boolean them(SuatChieu s) {
        String sql = "INSERT INTO suat_chieu "
                + "(ma_phim, ma_phong, ngay_chieu, gio_bat_dau, gio_ket_thuc, gia_ve) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getMaPhim());
            ps.setInt(2, s.getMaPhong());
            ps.setDate(3, s.getNgayChieu());
            ps.setTime(4, s.getGioBatDau());
            ps.setTime(5, s.getGioKetThuc());
            ps.setDouble(6, s.getGiaVe());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Xoa suat chieu (admin). Chi xoa duoc suat chua co ve nao ban.
    public static boolean xoa(int maSuatChieu) {
        String sql = "DELETE FROM suat_chieu WHERE ma_suat_chieu = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuatChieu);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
