// DAO cho bang phim: xem/tim kiem phim (khach) va CRUD (admin).
package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Phim;
import utils.DBContext;

public class PhimDAO {

    // Map 1 dong ResultSet sang model Phim.
    private static Phim map(ResultSet rs) throws SQLException {
        Phim p = new Phim();
        p.setMaPhim(rs.getInt("ma_phim"));
        p.setTenPhim(rs.getString("ten_phim"));
        p.setTheLoai(rs.getString("the_loai"));
        p.setThoiLuong(rs.getInt("thoi_luong"));
        p.setDaoDien(rs.getString("dao_dien"));
        p.setDienVien(rs.getString("dien_vien"));
        p.setQuocGia(rs.getString("quoc_gia"));
        p.setNgayKhoiChieu(rs.getDate("ngay_khoi_chieu"));
        int gioiHanTuoi = rs.getInt("gioi_han_tuoi");
        p.setGioiHanTuoi(rs.wasNull() ? null : gioiHanTuoi);
        p.setMoTa(rs.getString("mo_ta"));
        p.setTrailer(rs.getString("trailer"));
        p.setPoster(rs.getString("poster"));
        p.setTrangThai(rs.getString("trang_thai"));
        return p;
    }

    // Lay tat ca phim hien thi cho khach (an phim NGUNG_CHIEU).
    public static List<Phim> getAllHienThi() {
        List<Phim> list = new ArrayList<>();
        String sql = "SELECT * FROM phim WHERE trang_thai <> 'NGUNG_CHIEU' "
                + "ORDER BY ma_phim";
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

    // Lay phim co suat chieu (de chon o thanh dat ve nhanh). maRap = 0: lay o moi rap;
    // ngay = null: lay moi ngay. Chi lay phim chua ngung chieu.
    public static List<Phim> getCoSuatChieu(int maRap, Date ngay) {
        List<Phim> list = new ArrayList<>();
        String sql = "SELECT DISTINCT p.* FROM phim p "
                + "JOIN suat_chieu s ON p.ma_phim = s.ma_phim "
                + "JOIN phong_chieu pc ON s.ma_phong = pc.ma_phong "
                + "WHERE p.trang_thai <> 'NGUNG_CHIEU' AND (0 = ? OR pc.ma_rap = ?) ";
        if (ngay != null) {
            sql += "AND s.ngay_chieu = ? ";
        }
        sql += "ORDER BY p.ten_phim";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = 1;
            ps.setInt(i++, maRap);
            ps.setInt(i++, maRap);
            if (ngay != null) {
                ps.setDate(i++, ngay);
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

    // Tim kiem phim theo ten va the loai (theLoai rong thi khong loc the loai).
    // Tim phim theo ten va the loai.
    // Tu khoa duoc tach thanh tung tu (theo khoang trang), phim phai chua
    // TAT CA cac tu moi hien — go "Lat Mat Vong Tay Nang" van tim duoc
    // "Lat Mat 8: Vong Tay Nang" (truoc day chi tim dung ca cum lien nhau
    // nen go thieu "8:" la khong thay). Cac tu deu nap qua PreparedStatement
    // nen khong bi SQL injection.
    public static List<Phim> timKiem(String tuKhoa, String theLoai) {
        List<Phim> list = new ArrayList<>();
        String loai = (theLoai == null) ? "" : theLoai;
        // Tach tu khoa thanh tung tu, bo tu rong.
        List<String> dsTu = new ArrayList<>();
        String tu = (tuKhoa == null) ? "" : tuKhoa.trim();
        for (String w : tu.split("\\s+")) {
            if (!w.isEmpty()) {
                dsTu.add(w);
            }
        }
        StringBuilder sb = new StringBuilder(
                "SELECT * FROM phim WHERE trang_thai <> 'NGUNG_CHIEU' ");
        for (int i = 0; i < dsTu.size(); i++) {
            sb.append("AND ten_phim LIKE ? ");
        }
        sb.append("AND (? = '' OR the_loai = ?) ORDER BY ma_phim");
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            int idx = 1;
            for (String w : dsTu) {
                ps.setString(idx++, "%" + w + "%");
            }
            ps.setString(idx++, loai);
            ps.setString(idx, loai);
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

    // Lay 1 phim theo ma. Tra null neu khong co.
    public static Phim getById(int maPhim) {
        String sql = "SELECT * FROM phim WHERE ma_phim = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhim);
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

    // Lay tat ca phim cho admin (khong loc trang thai).
    public static List<Phim> getAll() {
        List<Phim> list = new ArrayList<>();
        String sql = "SELECT * FROM phim ORDER BY ma_phim";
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

    // Them phim moi (admin).
    public static boolean them(Phim p) {
        String sql = "INSERT INTO phim (ten_phim, the_loai, thoi_luong, dao_dien, "
                + "dien_vien, quoc_gia, ngay_khoi_chieu, gioi_han_tuoi, mo_ta, "
                + "trailer, poster, trang_thai) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setPhimParams(ps, p);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Cap nhat phim (admin).
    public static boolean capNhat(Phim p) {
        String sql = "UPDATE phim SET ten_phim = ?, the_loai = ?, thoi_luong = ?, "
                + "dao_dien = ?, dien_vien = ?, quoc_gia = ?, ngay_khoi_chieu = ?, "
                + "gioi_han_tuoi = ?, mo_ta = ?, trailer = ?, poster = ?, "
                + "trang_thai = ? WHERE ma_phim = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setPhimParams(ps, p);
            ps.setInt(13, p.getMaPhim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Gan 12 tham so chung cho INSERT/UPDATE phim (gioi_han_tuoi co the null).
    private static void setPhimParams(PreparedStatement ps, Phim p) throws SQLException {
        ps.setString(1, p.getTenPhim());
        ps.setString(2, p.getTheLoai());
        ps.setInt(3, p.getThoiLuong());
        ps.setString(4, p.getDaoDien());
        ps.setString(5, p.getDienVien());
        ps.setString(6, p.getQuocGia());
        ps.setDate(7, p.getNgayKhoiChieu());
        if (p.getGioiHanTuoi() == null) {
            ps.setNull(8, java.sql.Types.INTEGER);
        } else {
            ps.setInt(8, p.getGioiHanTuoi());
        }
        ps.setString(9, p.getMoTa());
        ps.setString(10, p.getTrailer());
        ps.setString(11, p.getPoster());
        ps.setString(12, p.getTrangThai());
    }

    // Ngung chieu phim (khong xoa cung, de giu lich su suat chieu/ve).
    // Doi trang thai phim (chi nhan 3 gia tri hop le: DANG_CHIEU, SAP_CHIEU,
    // NGUNG_CHIEU). Dung cho nut "Cho chieu" / "Chieu lai" o danh sach phim.
    public static boolean doiTrangThai(int maPhim, String trangThai) {
        if (!"DANG_CHIEU".equals(trangThai) && !"SAP_CHIEU".equals(trangThai)
                && !"NGUNG_CHIEU".equals(trangThai)) {
            return false;
        }
        String sql = "UPDATE phim SET trang_thai = ? WHERE ma_phim = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setInt(2, maPhim);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean ngungChieu(int maPhim) {
        String sql = "UPDATE phim SET trang_thai = 'NGUNG_CHIEU' WHERE ma_phim = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maPhim);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Lay danh sach the loai phim (dung cho o loc tren trang chu).
    public static List<String> getTheLoai() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT the_loai FROM phim ORDER BY the_loai";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("the_loai"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
