// DAO cho bang phong_chieu (chi doc, phuc vu form them suat chieu).
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.PhongChieu;
import utils.DBContext;

public class PhongChieuDAO {

    // Map 1 dong ResultSet (da JOIN rap_chieu) sang model PhongChieu.
    private static PhongChieu map(ResultSet rs) throws SQLException {
        PhongChieu pc = new PhongChieu();
        pc.setMaPhong(rs.getInt("ma_phong"));
        pc.setMaRap(rs.getInt("ma_rap"));
        pc.setTenPhong(rs.getString("ten_phong"));
        pc.setSucChua(rs.getInt("suc_chua"));
        pc.setTenRap(rs.getString("ten_rap"));
        return pc;
    }

    // Lay tat ca phong chieu kem ten rap.
    public static List<PhongChieu> getAll() {
        List<PhongChieu> list = new ArrayList<>();
        String sql = "SELECT pc.*, r.ten_rap FROM phong_chieu pc "
                + "JOIN rap_chieu r ON pc.ma_rap = r.ma_rap ORDER BY pc.ma_phong";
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

    // Lay 1 phong theo ma. Tra null neu khong co.
    public static PhongChieu getById(int maPhong) {
        String sql = "SELECT pc.*, r.ten_rap FROM phong_chieu pc "
                + "JOIN rap_chieu r ON pc.ma_rap = r.ma_rap WHERE pc.ma_phong = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhong);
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
