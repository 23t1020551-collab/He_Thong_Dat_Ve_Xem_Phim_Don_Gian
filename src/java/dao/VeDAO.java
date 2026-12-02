// DAO cho bang ve: kiem tra ghe da ban, lay ve chi tiet (JOIN day du),
// tim ve theo ma QR (phuc vu trang soat ve).
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import model.Ve;
import utils.DBContext;

public class VeDAO {

    // Cau JOIN chung lay day du thong tin hien thi cua ve:
    // ten phim, ngay/gio chieu, phong, rap, ghe, ten/SDT khach.
    private static final String SQL_CHI_TIET =
            "SELECT v.*, p.ten_phim, s.ngay_chieu, s.gio_bat_dau, "
            + "pc.ten_phong, r.ten_rap, r.dia_chi, "
            + "g.ma_so_ghe, g.loai_ghe, h.ma_tai_khoan, h.trang_thai_thanh_toan, "
            + "tk.ho_ten, tk.so_dien_thoai "
            + "FROM ve v "
            + "JOIN hoa_don h ON v.ma_hoa_don = h.ma_hoa_don "
            + "JOIN suat_chieu s ON v.ma_suat_chieu = s.ma_suat_chieu "
            + "JOIN phim p ON s.ma_phim = p.ma_phim "
            + "JOIN ghe g ON v.ma_ghe = g.ma_ghe "
            + "LEFT JOIN phong_chieu pc ON s.ma_phong = pc.ma_phong "
            + "LEFT JOIN rap_chieu r ON pc.ma_rap = r.ma_rap "
            + "LEFT JOIN tai_khoan tk ON h.ma_tai_khoan = tk.ma_tai_khoan ";

    // Map 1 dong ResultSet (da JOIN) sang model Ve, ke ca cac field hien thi.
    private static Ve mapChiTiet(ResultSet rs) throws SQLException {
        Ve v = new Ve();
        v.setMaVe(rs.getInt("ma_ve"));
        v.setMaHoaDon(rs.getInt("ma_hoa_don"));
        v.setMaSuatChieu(rs.getInt("ma_suat_chieu"));
        v.setMaGhe(rs.getInt("ma_ghe"));
        v.setMaVeQr(rs.getString("ma_ve_qr"));
        v.setGiaVe(rs.getDouble("gia_ve"));
        v.setTenPhim(rs.getString("ten_phim"));
        v.setNgayChieu(rs.getDate("ngay_chieu"));
        v.setGioBatDau(rs.getTime("gio_bat_dau"));
        v.setTenPhong(rs.getString("ten_phong"));
        v.setTenRap(rs.getString("ten_rap"));
        v.setDiaChiRap(rs.getString("dia_chi"));
        v.setMaSoGhe(rs.getString("ma_so_ghe"));
        v.setLoaiGhe(rs.getString("loai_ghe"));
        v.setHoTenKhach(rs.getString("ho_ten"));
        v.setSoDienThoaiKhach(rs.getString("so_dien_thoai"));
        v.setTrangThaiThanhToan(rs.getString("trang_thai_thanh_toan"));
        return v;
    }

    // Ghe nay o suat nay da co ve ban chua.
    // Ghe cua don da huy (DA_HUY) khong tinh la da ban (ghe duoc mo lai).
    public static boolean daBan(int maSuatChieu, int maGhe) {
        String sql = "SELECT COUNT(*) FROM ve v JOIN hoa_don h "
                + "ON v.ma_hoa_don = h.ma_hoa_don "
                + "WHERE v.ma_suat_chieu = ? AND v.ma_ghe = ? "
                + "AND h.trang_thai_thanh_toan <> 'DA_HUY'";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuatChieu);
            ps.setInt(2, maGhe);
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

    // Lay tap ma ghe da ban o 1 suat chieu (dung ve so do ghe).
    // Ghe cua don da huy (DA_HUY) khong tinh la da ban (ghe duoc mo lai).
    public static Set<Integer> getGheDaBan(int maSuatChieu) {
        Set<Integer> set = new HashSet<>();
        String sql = "SELECT v.ma_ghe FROM ve v JOIN hoa_don h "
                + "ON v.ma_hoa_don = h.ma_hoa_don "
                + "WHERE v.ma_suat_chieu = ? "
                + "AND h.trang_thai_thanh_toan <> 'DA_HUY'";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuatChieu);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    set.add(rs.getInt("ma_ghe"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return set;
    }

    // Tim ve theo ma QR (cot ve.ma_ve_qr), dung cho trang soat ve.
    // Chi map cac field co ban cua bang ve.
    public static Ve timVeTheoMaVeQr(String maVeQr) {
        String sql = "SELECT * FROM ve WHERE ma_ve_qr = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maVeQr);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Ve v = new Ve();
                    v.setMaVe(rs.getInt("ma_ve"));
                    v.setMaHoaDon(rs.getInt("ma_hoa_don"));
                    v.setMaSuatChieu(rs.getInt("ma_suat_chieu"));
                    v.setMaGhe(rs.getInt("ma_ghe"));
                    v.setMaVeQr(rs.getString("ma_ve_qr"));
                    v.setGiaVe(rs.getDouble("gia_ve"));
                    return v;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Lay chi tiet 1 ve cua dung user do (khach xem ve cua minh).
    // Tra null neu ve khong thuoc ve user nay.
    public static Ve getVeChiTietById(int maVe, int maTaiKhoan) {
        String sql = SQL_CHI_TIET + "WHERE v.ma_ve = ? AND h.ma_tai_khoan = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maVe);
            ps.setInt(2, maTaiKhoan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapChiTiet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Lay chi tiet 1 ve bat ky (admin soat ve / xem ve).
    public static Ve getVeChiTietByIdAdmin(int maVe) {
        String sql = SQL_CHI_TIET + "WHERE v.ma_ve = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maVe);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapChiTiet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Lay tat ca ve cua 1 user (lich su dat ve), ve moi nhat len truoc.
    public static List<Ve> getVeChiTietByUser(int maTaiKhoan) {
        List<Ve> list = new ArrayList<>();
        String sql = SQL_CHI_TIET
                + "WHERE h.ma_tai_khoan = ? ORDER BY v.ma_ve DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maTaiKhoan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapChiTiet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
