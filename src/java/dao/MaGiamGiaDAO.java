// DAO cho bang ma_giam_gia: quan tri danh sach ma giam gia.
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.MaGiamGia;
import utils.DBContext;

public class MaGiamGiaDAO {

    // Lay toan bo ma (ca dang ap dung va da tat), ma moi nhat truoc.
    public static List<MaGiamGia> getAll() {
        List<MaGiamGia> list = new ArrayList<>();
        String sql = "SELECT * FROM ma_giam_gia ORDER BY ma_khuyen_mai DESC";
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

    // Lay 1 ma theo id. Tra null neu khong co.
    public static MaGiamGia getById(int maKhuyenMai) {
        String sql = "SELECT * FROM ma_giam_gia WHERE ma_khuyen_mai = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKhuyenMai);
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

    // Them ma moi. Ma code la UNIQUE nen them trung se that bai.
    public static boolean them(MaGiamGia m) {
        String sql = "INSERT INTO ma_giam_gia (ma_code, phan_tram_giam, gia_tri_don_toi_thieu,"
                + " so_luong, ngay_bat_dau, ngay_ket_thuc, trang_thai)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getMaCode());
            ps.setInt(2, m.getPhanTramGiam());
            ps.setDouble(3, m.getGiaTriDonToiThieu());
            ps.setInt(4, m.getSoLuong());
            ps.setDate(5, m.getNgayBatDau());
            ps.setDate(6, m.getNgayKetThuc());
            ps.setInt(7, m.getTrangThai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Cap nhat ma da co.
    public static boolean capNhat(MaGiamGia m) {
        String sql = "UPDATE ma_giam_gia SET ma_code = ?, phan_tram_giam = ?,"
                + " gia_tri_don_toi_thieu = ?, so_luong = ?, ngay_bat_dau = ?,"
                + " ngay_ket_thuc = ?, trang_thai = ? WHERE ma_khuyen_mai = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getMaCode());
            ps.setInt(2, m.getPhanTramGiam());
            ps.setDouble(3, m.getGiaTriDonToiThieu());
            ps.setInt(4, m.getSoLuong());
            ps.setDate(5, m.getNgayBatDau());
            ps.setDate(6, m.getNgayKetThuc());
            ps.setInt(7, m.getTrangThai());
            ps.setInt(8, m.getMaKhuyenMai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Tat / bat lai ma (1 = dang ap dung, 0 = da tat).
    public static boolean doiTrangThai(int maKhuyenMai, int trangThai) {
        String sql = "UPDATE ma_giam_gia SET trang_thai = ? WHERE ma_khuyen_mai = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trangThai);
            ps.setInt(2, maKhuyenMai);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Map 1 dong ResultSet sang MaGiamGia.
    private static MaGiamGia map(ResultSet rs) throws SQLException {
        MaGiamGia m = new MaGiamGia();
        m.setMaKhuyenMai(rs.getInt("ma_khuyen_mai"));
        m.setMaCode(rs.getString("ma_code"));
        m.setPhanTramGiam(rs.getInt("phan_tram_giam"));
        m.setGiaTriDonToiThieu(rs.getDouble("gia_tri_don_toi_thieu"));
        m.setSoLuong(rs.getInt("so_luong"));
        m.setNgayBatDau(rs.getDate("ngay_bat_dau"));
        m.setNgayKetThuc(rs.getDate("ngay_ket_thuc"));
        m.setTrangThai(rs.getInt("trang_thai"));
        return m;
    }
}
