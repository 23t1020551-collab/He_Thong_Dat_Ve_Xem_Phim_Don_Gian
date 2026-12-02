// DAO cho bang mon_an: lay menu dang ban va gia mon an
// (gia dung de tinh tong tien khi checkout).
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.MonAn;
import utils.DBContext;

public class MonAnDAO {

    // Lay toan bo mon dang ban (trang_thai = 1), sap theo gia tang dan.
    public static List<MonAn> getDangBan() {
        List<MonAn> list = new ArrayList<>();
        String sql = "SELECT * FROM mon_an WHERE trang_thai = 1 ORDER BY gia ASC";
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

    // Lay toan bo mon (ca dang ban va ngung ban) cho trang quan tri.
    public static List<MonAn> getAll() {
        List<MonAn> list = new ArrayList<>();
        String sql = "SELECT * FROM mon_an ORDER BY ma_mon_an";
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

    // Lay 1 mon theo ma. Tra null neu khong co.
    public static MonAn getById(int maMonAn) {
        String sql = "SELECT * FROM mon_an WHERE ma_mon_an = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maMonAn);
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

    // Them mon moi.
    public static boolean them(MonAn m) {
        String sql = "INSERT INTO mon_an (ten_mon, gia, so_luong, hinh_anh, mo_ta, trang_thai)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getTenMon());
            ps.setDouble(2, m.getGia());
            ps.setInt(3, m.getSoLuong());
            ps.setString(4, m.getHinhAnh());
            ps.setString(5, m.getMoTa());
            ps.setInt(6, m.getTrangThai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Cap nhat mon da co.
    public static boolean capNhat(MonAn m) {
        String sql = "UPDATE mon_an SET ten_mon = ?, gia = ?, so_luong = ?,"
                + " hinh_anh = ?, mo_ta = ?, trang_thai = ? WHERE ma_mon_an = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getTenMon());
            ps.setDouble(2, m.getGia());
            ps.setInt(3, m.getSoLuong());
            ps.setString(4, m.getHinhAnh());
            ps.setString(5, m.getMoTa());
            ps.setInt(6, m.getTrangThai());
            ps.setInt(7, m.getMaMonAn());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Doi trang thai ban / ngung ban (1 = dang ban, 0 = ngung ban).
    public static boolean doiTrangThai(int maMonAn, int trangThai) {
        String sql = "UPDATE mon_an SET trang_thai = ? WHERE ma_mon_an = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trangThai);
            ps.setInt(2, maMonAn);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Lay gia cac mon dang ban theo danh sach id (dung trong transaction
    // dat ve: chi nhan List<Integer> da parse san nen lap "?" la an toan).
    // Mon ngung ban hoac khong ton tai se khong co trong map -> caller bao loi.
    // Tra ve: maMonAn -> gia.
    public static Map<Integer, Double> getGiaTheoIds(Connection conn, List<Integer> dsId)
            throws SQLException {
        Map<Integer, Double> map = new HashMap<>();
        if (dsId == null || dsId.isEmpty()) {
            return map;
        }
        StringBuilder sb = new StringBuilder(
                "SELECT ma_mon_an, gia FROM mon_an "
                + "WHERE trang_thai = 1 AND ma_mon_an IN (");
        for (int i = 0; i < dsId.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append("?");
        }
        sb.append(")");
        try (PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < dsId.size(); i++) {
                ps.setInt(i + 1, dsId.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getInt("ma_mon_an"), rs.getDouble("gia"));
                }
            }
        }
        return map;
    }

    // Map 1 dong ResultSet sang MonAn.
    private static MonAn map(ResultSet rs) throws SQLException {
        MonAn m = new MonAn();
        m.setMaMonAn(rs.getInt("ma_mon_an"));
        m.setTenMon(rs.getString("ten_mon"));
        m.setGia(rs.getDouble("gia"));
        m.setSoLuong(rs.getInt("so_luong"));
        m.setHinhAnh(rs.getString("hinh_anh"));
        m.setMoTa(rs.getString("mo_ta"));
        m.setTrangThai(rs.getInt("trang_thai"));
        return m;
    }
}
