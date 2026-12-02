// DAO cho bang tam_giu_ghe: giu ghe tam 5 phut khi khach chon ghe,
// kiem tra hold con han, don dep hold het han.
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

import utils.DBContext;

public class TamGiuGheDAO {

    // Xoa tat ca hold da het han (goi dau moi lan ve so do ghe).
    public static void xoaHetHan() {
        String sql = "DELETE FROM tam_giu_ghe WHERE thoi_gian_het_han < NOW()";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Lay cac ghe dang duoc giu o 1 suat: maGhe -> maTaiKhoan nguoi giu.
    // Chi lay hold con han.
    public static Map<Integer, Integer> layGheDangGiu(int maSuatChieu) {
        Map<Integer, Integer> map = new HashMap<>();
        String sql = "SELECT ma_ghe, ma_tai_khoan FROM tam_giu_ghe "
                + "WHERE ma_suat_chieu = ? AND thoi_gian_het_han > NOW()";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuatChieu);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getInt("ma_ghe"), rs.getInt("ma_tai_khoan"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    // Giu 1 ghe cho user, het han sau 5 phut.
    public static boolean giuGhe(int maSuatChieu, int maGhe, int maTaiKhoan) {
        String sql = "INSERT INTO tam_giu_ghe "
                + "(ma_suat_chieu, ma_ghe, ma_tai_khoan, thoi_gian_het_han, ngay_tao) "
                + "VALUES (?, ?, ?, DATE_ADD(NOW(), INTERVAL 5 MINUTE), NOW())";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuatChieu);
            ps.setInt(2, maGhe);
            ps.setInt(3, maTaiKhoan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Xoa toan bo hold cua 1 user o 1 suat (sau khi dat ve xong hoac huy chon).
    public static boolean xoaGiuCuaToi(int maSuatChieu, int maTaiKhoan) {
        String sql = "DELETE FROM tam_giu_ghe "
                + "WHERE ma_suat_chieu = ? AND ma_tai_khoan = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuatChieu);
            ps.setInt(2, maTaiKhoan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Lay moc het han som nhat cua cac hold con han cua user o 1 suat
    // (de dong ho dem nguoc hien dung thoi gian con lai that, ke ca khi
    // nguoi dung F5 lai trang xac nhan). Tra ve null neu khong con hold nao.
    public static Timestamp layThoiGianHetHan(int maSuatChieu, int maTaiKhoan) {
        String sql = "SELECT MIN(thoi_gian_het_han) AS het_han FROM tam_giu_ghe "
                + "WHERE ma_suat_chieu = ? AND ma_tai_khoan = ? "
                + "AND thoi_gian_het_han > NOW()";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuatChieu);
            ps.setInt(2, maTaiKhoan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getTimestamp("het_han");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Ghe nay user nay con dang giu hop le (chua het han) khong.
    public static boolean conGiuHopLe(int maSuatChieu, int maGhe, int maTaiKhoan) {
        String sql = "SELECT COUNT(*) FROM tam_giu_ghe "
                + "WHERE ma_suat_chieu = ? AND ma_ghe = ? AND ma_tai_khoan = ? "
                + "AND thoi_gian_het_han > NOW()";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuatChieu);
            ps.setInt(2, maGhe);
            ps.setInt(3, maTaiKhoan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
