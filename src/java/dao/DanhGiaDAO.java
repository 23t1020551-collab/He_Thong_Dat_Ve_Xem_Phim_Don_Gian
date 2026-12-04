// DAO cho bang danh_gia: 1 tai khoan chi danh gia 1 phim 1 lan
// (danh gia lai thi cap nhat len ban cu).
// Moi truy van deu dung PreparedStatement.
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.DanhGia;
import utils.DBContext;

public class DanhGiaDAO {

    // Them hoac cap nhat danh gia: user da danh gia phim nay thi UPDATE
    // len ban cu, chua thi INSERT ban moi.
    public static void themHoacCapNhat(int maPhim, int maTaiKhoan,
                                       int soSao, String noiDung) {
        String sqlTim = "SELECT ma_danh_gia FROM danh_gia "
                + "WHERE ma_phim = ? AND ma_tai_khoan = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlTim)) {
            ps.setInt(1, maPhim);
            ps.setInt(2, maTaiKhoan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Da danh gia roi: cap nhat sao + noi dung + thoi gian.
                    String sqlSua = "UPDATE danh_gia SET so_sao = ?, "
                            + "noi_dung = ?, ngay_danh_gia = NOW() "
                            + "WHERE ma_danh_gia = ?";
                    try (PreparedStatement psSua = conn.prepareStatement(sqlSua)) {
                        psSua.setInt(1, soSao);
                        psSua.setString(2, noiDung);
                        psSua.setInt(3, rs.getInt("ma_danh_gia"));
                        psSua.executeUpdate();
                    }
                } else {
                    // Chua danh gia: them moi (ngay_danh_gia mac dinh NOW()).
                    String sqlThem = "INSERT INTO danh_gia "
                            + "(ma_phim, ma_tai_khoan, so_sao, noi_dung) "
                            + "VALUES (?, ?, ?, ?)";
                    try (PreparedStatement psThem = conn.prepareStatement(sqlThem)) {
                        psThem.setInt(1, maPhim);
                        psThem.setInt(2, maTaiKhoan);
                        psThem.setInt(3, soSao);
                        psThem.setString(4, noiDung);
                        psThem.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Lay tat ca danh gia cua 1 phim, moi nhat len truoc, kem ten nguoi danh gia.
    public static List<DanhGia> getByPhim(int maPhim) {
        List<DanhGia> list = new ArrayList<>();
        String sql = "SELECT dg.*, tk.ho_ten FROM danh_gia dg "
                + "JOIN tai_khoan tk ON dg.ma_tai_khoan = tk.ma_tai_khoan "
                + "WHERE dg.ma_phim = ? ORDER BY dg.ngay_danh_gia DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DanhGia d = new DanhGia();
                    d.setMaDanhGia(rs.getInt("ma_danh_gia"));
                    d.setMaPhim(rs.getInt("ma_phim"));
                    d.setMaTaiKhoan(rs.getInt("ma_tai_khoan"));
                    d.setSoSao(rs.getInt("so_sao"));
                    d.setNoiDung(rs.getString("noi_dung"));
                    d.setNgayDanhGia(rs.getTimestamp("ngay_danh_gia"));
                    d.setHoTen(rs.getString("ho_ten"));
                    list.add(d);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Diem trung binh + so luot danh gia cua 1 phim.
    // Tra ve mang double[2]: [0] = diem trung binh, [1] = so luot.
    // Chua co ai danh gia thi tra {0, 0}.
    public static double[] getDiemTrungBinh(int maPhim) {
        double[] ketQua = {0, 0};
        String sql = "SELECT AVG(so_sao) AS diem_tb, COUNT(*) AS so_luot "
                + "FROM danh_gia WHERE ma_phim = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhim);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ketQua[0] = rs.getDouble("diem_tb");
                    ketQua[1] = rs.getInt("so_luot");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ketQua;
    }
}
