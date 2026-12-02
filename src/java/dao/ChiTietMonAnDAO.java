// DAO cho bang chi_tiet_mon_an: luu mon an kem theo 1 hoa don
// (trong transaction dat ve) va doc lai de hien thi.
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.ChiTietMonAn;
import utils.DBContext;

public class ChiTietMonAnDAO {

    // Them 1 dong chi tiet mon an vao hoa don.
    // Dung Connection do caller truyen vao (chay trong transaction dat ve).
    public static boolean themChiTiet(Connection conn, int maHoaDon, int maMonAn,
                               int soLuong, double donGia) throws SQLException {
        String sql = "INSERT INTO chi_tiet_mon_an "
                + "(ma_hoa_don, ma_mon_an, so_luong, don_gia) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHoaDon);
            ps.setInt(2, maMonAn);
            ps.setInt(3, soLuong);
            ps.setDouble(4, donGia);
            return ps.executeUpdate() > 0;
        }
    }

    // Lay cac mon an cua 1 hoa don, kem ten mon (JOIN mon_an).
    public static List<ChiTietMonAn> getByHoaDon(int maHoaDon) {
        List<ChiTietMonAn> list = new ArrayList<>();
        String sql = "SELECT c.*, m.ten_mon FROM chi_tiet_mon_an c "
                + "JOIN mon_an m ON c.ma_mon_an = m.ma_mon_an "
                + "WHERE c.ma_hoa_don = ? ORDER BY c.ma_chi_tiet";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHoaDon);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietMonAn c = new ChiTietMonAn();
                    c.setMaChiTiet(rs.getInt("ma_chi_tiet"));
                    c.setMaHoaDon(rs.getInt("ma_hoa_don"));
                    c.setMaMonAn(rs.getInt("ma_mon_an"));
                    c.setTenMon(rs.getString("ten_mon"));
                    c.setSoLuong(rs.getInt("so_luong"));
                    c.setDonGia(rs.getDouble("don_gia"));
                    list.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
