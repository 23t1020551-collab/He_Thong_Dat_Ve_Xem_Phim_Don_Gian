// DAO cho bang rap_chieu (chi doc).
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.RapChieu;
import utils.DBContext;

public class RapChieuDAO {

    // Map 1 dong ResultSet sang model RapChieu.
    private static RapChieu map(ResultSet rs) throws SQLException {
        RapChieu r = new RapChieu();
        r.setMaRap(rs.getInt("ma_rap"));
        r.setTenRap(rs.getString("ten_rap"));
        r.setDiaChi(rs.getString("dia_chi"));
        r.setSoDienThoai(rs.getString("so_dien_thoai"));
        return r;
    }

    // Lay tat ca rap chieu.
    public static List<RapChieu> getAll() {
        List<RapChieu> list = new ArrayList<>();
        String sql = "SELECT * FROM rap_chieu ORDER BY ma_rap";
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

    // Lay 1 rap theo ma. Tra null neu khong co.
    public static RapChieu getById(int maRap) {
        String sql = "SELECT * FROM rap_chieu WHERE ma_rap = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maRap);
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
}
