// DAO cho bang tai_khoan: dang nhap (tim theo email),
// dang ky, cap nhat ho so ca nhan.
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.TaiKhoan;
import utils.DBContext;

public class TaiKhoanDAO {

    // Map 1 dong ResultSet sang model TaiKhoan.
    private static TaiKhoan map(ResultSet rs) throws SQLException {
        TaiKhoan tk = new TaiKhoan();
        tk.setMaTaiKhoan(rs.getInt("ma_tai_khoan"));
        tk.setHoTen(rs.getString("ho_ten"));
        tk.setEmail(rs.getString("email"));
        tk.setSoDienThoai(rs.getString("so_dien_thoai"));
        tk.setMatKhau(rs.getString("mat_khau"));
        tk.setGioiTinh(rs.getString("gioi_tinh"));
        tk.setNgaySinh(rs.getDate("ngay_sinh"));
        tk.setVaiTro(rs.getString("vai_tro"));
        tk.setTrangThai(rs.getInt("trang_thai"));
        tk.setNgayTao(rs.getTimestamp("ngay_tao"));
        return tk;
    }

    // Tim tai khoan theo email (dung cho dang nhap). Tra null neu khong co.
    public static TaiKhoan getByEmail(String email) {
        String sql = "SELECT * FROM tai_khoan WHERE email = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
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

    // Dang ky tai khoan khach hang moi.
    // Tra false neu trung email hoac so dien thoai (UNIQUE) hoac loi DB.
    public static boolean dangKy(TaiKhoan tk) {
        String sql = "INSERT INTO tai_khoan "
                + "(ho_ten, email, so_dien_thoai, mat_khau, vai_tro, trang_thai) "
                + "VALUES (?, ?, ?, ?, 'KHACH_HANG', 1)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tk.getHoTen());
            ps.setString(2, tk.getEmail());
            ps.setString(3, tk.getSoDienThoai());
            ps.setString(4, tk.getMatKhau());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // Trung email hoac so_dien_thoai (UNIQUE) cung roi vao day -> tra false
            return false;
        }
    }

    // Cap nhat ho so ca nhan (khong doi email, mat khau, vai tro).
    public static boolean capNhatHoSo(TaiKhoan tk) {
        String sql = "UPDATE tai_khoan SET ho_ten = ?, so_dien_thoai = ?, "
                + "gioi_tinh = ?, ngay_sinh = ? WHERE ma_tai_khoan = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tk.getHoTen());
            ps.setString(2, tk.getSoDienThoai());
            ps.setString(3, tk.getGioiTinh());
            ps.setDate(4, tk.getNgaySinh());
            ps.setInt(5, tk.getMaTaiKhoan());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
