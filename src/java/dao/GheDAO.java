// DAO cho bang ghe: lay ghe theo phong, lay ghe theo danh sach ma.
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Ghe;
import utils.DBContext;

public class GheDAO {

    // Map 1 dong ResultSet sang model Ghe.
    private static Ghe map(ResultSet rs) throws SQLException {
        Ghe g = new Ghe();
        g.setMaGhe(rs.getInt("ma_ghe"));
        g.setMaPhong(rs.getInt("ma_phong"));
        g.setMaSoGhe(rs.getString("ma_so_ghe"));
        g.setLoaiGhe(rs.getString("loai_ghe"));
        return g;
    }

    // Lay tat ca ghe cua 1 phong, sap xep theo ma ghe.
    public static List<Ghe> getByPhong(int maPhong) {
        List<Ghe> list = new ArrayList<>();
        String sql = "SELECT * FROM ghe WHERE ma_phong = ? ORDER BY ma_ghe";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhong);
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

    // Lay cac ghe theo danh sach ma ghe.
    // Chi nhan List<Integer> da parse san (khong nhan chuoi tu nguoi dung)
    // nen viec lap "?" theo so luong la an toan.
    public static List<Ghe> getByIds(List<Integer> dsMaGhe) {
        List<Ghe> list = new ArrayList<>();
        if (dsMaGhe == null || dsMaGhe.isEmpty()) {
            return list;
        }
        StringBuilder sb = new StringBuilder("SELECT * FROM ghe WHERE ma_ghe IN (");
        for (int i = 0; i < dsMaGhe.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append("?");
        }
        sb.append(") ORDER BY ma_ghe");
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < dsMaGhe.size(); i++) {
                ps.setInt(i + 1, dsMaGhe.get(i));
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
}
