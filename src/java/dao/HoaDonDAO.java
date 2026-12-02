// DAO cho bang hoa_don: tao hoa don trong transaction dat ve,
// lay danh sach hoa don cho admin.
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.HoaDon;
import utils.DBContext;

public class HoaDonDAO {

    // Tao hoa don trong 1 transaction dat ve.
    // Dung Connection do caller truyen vao (khong tu dong/m dong),
    // tra ve ma_hoa_don vua sinh ra, -1 neu that bai.
    // trangThai: 'DA_THANH_TOAN' (tien mat) hoac 'CHO_THANH_TOAN'
    // (chuyen khoan, cho nhan vien xac nhan da nhan tien).
    public static int taoHoaDon(Connection conn, int maTaiKhoan, double tongTien,
                         String phuongThuc, String trangThai) throws SQLException {
        if (!"DA_THANH_TOAN".equals(trangThai) && !"CHO_THANH_TOAN".equals(trangThai)) {
            trangThai = "DA_THANH_TOAN";
        }
        String sql = "INSERT INTO hoa_don "
                + "(ma_tai_khoan, tong_tien, phuong_thuc_thanh_toan, "
                + "trang_thai_thanh_toan) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, maTaiKhoan);
            ps.setDouble(2, tongTien);
            ps.setString(3, phuongThuc);
            ps.setString(4, trangThai);
            if (ps.executeUpdate() == 0) {
                return -1;
            }
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    // Lay 1 hoa don theo ma (kem ten/SDT khach va so luong ve), null neu khong co.
    public static HoaDon getById(int maHoaDon) {
        String sql = "SELECT h.*, tk.ho_ten, tk.so_dien_thoai, "
                + "(SELECT COUNT(*) FROM ve v WHERE v.ma_hoa_don = h.ma_hoa_don) "
                + "AS so_luong_ve "
                + "FROM hoa_don h JOIN tai_khoan tk "
                + "ON h.ma_tai_khoan = tk.ma_tai_khoan "
                + "WHERE h.ma_hoa_don = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHoaDon);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    HoaDon h = new HoaDon();
                    h.setMaHoaDon(rs.getInt("ma_hoa_don"));
                    h.setMaTaiKhoan(rs.getInt("ma_tai_khoan"));
                    int km = rs.getInt("ma_khuyen_mai");
                    h.setMaKhuyenMai(rs.wasNull() ? null : km);
                    h.setNgayDat(rs.getTimestamp("ngay_dat"));
                    h.setTongTien(rs.getDouble("tong_tien"));
                    h.setPhuongThucThanhToan(rs.getString("phuong_thuc_thanh_toan"));
                    h.setTrangThaiThanhToan(rs.getString("trang_thai_thanh_toan"));
                    h.setHoTenKhach(rs.getString("ho_ten"));
                    h.setSoDienThoaiKhach(rs.getString("so_dien_thoai"));
                    h.setSoLuongVe(rs.getInt("so_luong_ve"));
                    return h;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Nhan vien xac nhan da nhan tien chuyen khoan: don CHO_THANH_TOAN
    // chuyen sang DA_THANH_TOAN. Chi doi dung don dang cho (tra false neu
    // don khong ton tai hoac da o trang thai khac).
    public static boolean xacNhanThanhToan(int maHoaDon) {
        String sql = "UPDATE hoa_don SET trang_thai_thanh_toan = 'DA_THANH_TOAN' "
                + "WHERE ma_hoa_don = ? AND trang_thai_thanh_toan = 'CHO_THANH_TOAN'";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHoaDon);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Huy don dang cho thanh toan (chi don CHO_THANH_TOAN moi huy duoc).
    // Ghe cua don bi huy se duoc mo lai (xem VeDAO.daBan / getGheDaBan).
    public static boolean huyHoaDon(int maHoaDon) {
        String sql = "UPDATE hoa_don SET trang_thai_thanh_toan = 'DA_HUY' "
                + "WHERE ma_hoa_don = ? AND trang_thai_thanh_toan = 'CHO_THANH_TOAN'";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHoaDon);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Lay tat ca hoa don cho admin, kem ten/SDT khach va so luong ve.
    // Dung subquery dem ve thay cho GROUP BY de tranh loi ONLY_FULL_GROUP_BY.
    public static List<HoaDon> getAll() {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT h.*, tk.ho_ten, tk.so_dien_thoai, "
                + "(SELECT COUNT(*) FROM ve v WHERE v.ma_hoa_don = h.ma_hoa_don) "
                + "AS so_luong_ve "
                + "FROM hoa_don h JOIN tai_khoan tk "
                + "ON h.ma_tai_khoan = tk.ma_tai_khoan "
                + "ORDER BY h.ma_hoa_don DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                HoaDon h = new HoaDon();
                h.setMaHoaDon(rs.getInt("ma_hoa_don"));
                h.setMaTaiKhoan(rs.getInt("ma_tai_khoan"));
                int km = rs.getInt("ma_khuyen_mai");
                h.setMaKhuyenMai(rs.wasNull() ? null : km);
                h.setNgayDat(rs.getTimestamp("ngay_dat"));
                h.setTongTien(rs.getDouble("tong_tien"));
                h.setPhuongThucThanhToan(rs.getString("phuong_thuc_thanh_toan"));
                h.setTrangThaiThanhToan(rs.getString("trang_thai_thanh_toan"));
                h.setHoTenKhach(rs.getString("ho_ten"));
                h.setSoDienThoaiKhach(rs.getString("so_dien_thoai"));
                h.setSoLuongVe(rs.getInt("so_luong_ve"));
                list.add(h);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
