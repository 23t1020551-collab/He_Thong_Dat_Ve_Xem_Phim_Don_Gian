// Service dat ve: tinh gia ve theo loai ghe va dat ve trong 1 transaction
// (kiem tra trung ghe + hold het han, tao hoa don + ve, xoa hold).
// KHONG dung ten phuong thuc doGet/doPost/doDelete o day.
package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import dao.ChiTietMonAnDAO;
import dao.HoaDonDAO;
import dao.MonAnDAO;
import dao.TamGiuGheDAO;
import model.Ve;
import utils.DBContext;

public class BookingService {

    // Gia ve theo loai ghe, dua tren gia goc cua suat chieu.
    // THUONG: gia goc; VIP: +20.000; DOI: gap doi (ghe doi 2 nguoi).
    public static double tinhGiaVe(double giaGoc, String loaiGhe) {
        if ("VIP".equalsIgnoreCase(loaiGhe)) {
            return giaGoc + 20000;
        }
        if ("DOI".equalsIgnoreCase(loaiGhe)) {
            return giaGoc * 2;
        }
        return giaGoc;
    }

    // Dat ve trong 1 transaction. Cac buoc:
    //  1. Kiem tra tung ghe: chua ban, va user con giu hop le.
    //  2. Tinh tong tien theo loai ghe tung ghe + tien bap nuoc (neu co).
    //  3. Tao hoa don, insert tung ve (ma_ve_qr = UUID)
    //     va insert chi_tiet_mon_an cho cac mon da chon.
    //     Tien mat -> hoa don DA_THANH_TOAN ngay; chuyen khoan ->
    //     hoa don CHO_THANH_TOAN, cho nhan vien xac nhan da nhan tien.
    //  4. Xoa hold cua user o suat nay, commit.
    // Loi o bat ky buoc nao -> rollback va throw Exception.
    // Tra ve danh sach Ve vua tao (co maVe, maVeQr, giaVe...).
    // dsMonAn: maMonAn -> so luong (co the null hoac rong neu khong chon mon nao).
    public static List<Ve> datVe(int maTaiKhoan, int maSuatChieu,
                          List<Integer> dsMaGhe, String phuongThuc,
                          Map<Integer, Integer> dsMonAn) throws Exception {
        if (dsMaGhe == null || dsMaGhe.isEmpty()) {
            throw new Exception("Chua chon ghe nao");
        }
        if (phuongThuc == null || phuongThuc.isEmpty()) {
            phuongThuc = "TIEN_MAT";
        }

        Connection conn = null;
        try {
            conn = DBContext.getConnection();
            if (conn == null) {
                throw new Exception("Khong ket noi duoc co so du lieu");
            }
            conn.setAutoCommit(false);

            // 1. Kiem tra tung ghe (dung chung 1 Connection cua transaction
            // cho bang ve; hold doc qua TamGiuGheDAO vi hold la du lieu
            // da commit tu request chon ghe truoc do).
            for (int maGhe : dsMaGhe) {
                if (daBan(conn, maSuatChieu, maGhe)) {
                    throw new Exception("Ghe da duoc dat");
                }
                if (!TamGiuGheDAO.conGiuHopLe(maSuatChieu, maGhe, maTaiKhoan)) {
                    throw new Exception("Giu ghe da het han, vui long chon lai");
                }
            }

            // 2. Lay gia goc cua suat + loai ghe tung ghe, tinh tong tien.
            double giaGoc = layGiaVeSuat(conn, maSuatChieu);
            Map<Integer, String> loaiGheMap = layLoaiGhe(conn, dsMaGhe);
            double tongTien = 0;
            Map<Integer, Double> giaTungGhe = new HashMap<>();
            for (int maGhe : dsMaGhe) {
                String loaiGhe = loaiGheMap.get(maGhe);
                if (loaiGhe == null) {
                    throw new Exception("Ghe khong ton tai");
                }
                double gia = tinhGiaVe(giaGoc, loaiGhe);
                giaTungGhe.put(maGhe, gia);
                tongTien += gia;
            }

            // Cong tien bap nuoc / do an kem (neu co): lay gia that tu DB,
            // chi chap nhan mon dang ban, so luong 1..10 moi mon.
            Map<Integer, Double> giaMonAn = new HashMap<>();
            if (dsMonAn != null && !dsMonAn.isEmpty()) {
                List<Integer> dsIdMon = new ArrayList<>(dsMonAn.keySet());
                giaMonAn = MonAnDAO.getGiaTheoIds(conn, dsIdMon);
                for (Map.Entry<Integer, Integer> e : dsMonAn.entrySet()) {
                    int soLuong = e.getValue() == null ? 0 : e.getValue();
                    if (soLuong < 1 || soLuong > 10) {
                        throw new Exception("So luong mon an khong hop le");
                    }
                    Double gia = giaMonAn.get(e.getKey());
                    if (gia == null) {
                        throw new Exception("Mon an khong ton tai hoac da ngung ban");
                    }
                    tongTien += gia * soLuong;
                }
            }

            // 3. Tao hoa don, lay ma_hoa_don vua sinh.
            // Tien mat thi DA_THANH_TOAN ngay; chuyen khoan thi CHO_THANH_TOAN
            // (cho nhan vien xac nhan da nhan tien moi tinh la da thanh toan).
            String trangThai = "CHUYEN_KHOAN".equals(phuongThuc)
                    ? "CHO_THANH_TOAN" : "DA_THANH_TOAN";
            int maHoaDon = HoaDonDAO.taoHoaDon(conn, maTaiKhoan, tongTien,
                                               phuongThuc, trangThai);
            if (maHoaDon <= 0) {
                throw new Exception("Khong tao duoc hoa don");
            }

            // Insert tung ve, moi ve 1 ma QR rieng (UUID).
            List<Ve> dsVe = new ArrayList<>();
            String sqlVe = "INSERT INTO ve "
                    + "(ma_hoa_don, ma_suat_chieu, ma_ghe, ma_ve_qr, gia_ve) "
                    + "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(
                    sqlVe, Statement.RETURN_GENERATED_KEYS)) {
                for (int maGhe : dsMaGhe) {
                    String maVeQr = UUID.randomUUID().toString();
                    ps.setInt(1, maHoaDon);
                    ps.setInt(2, maSuatChieu);
                    ps.setInt(3, maGhe);
                    ps.setString(4, maVeQr);
                    ps.setDouble(5, giaTungGhe.get(maGhe));
                    if (ps.executeUpdate() == 0) {
                        throw new Exception("Khong tao duoc ve");
                    }
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            Ve v = new Ve();
                            v.setMaVe(rs.getInt(1));
                            v.setMaHoaDon(maHoaDon);
                            v.setMaSuatChieu(maSuatChieu);
                            v.setMaGhe(maGhe);
                            v.setMaVeQr(maVeQr);
                            v.setGiaVe(giaTungGhe.get(maGhe));
                            dsVe.add(v);
                        }
                    }
                }
            }

            // Luu cac mon an kem theo hoa don (don gia tai thoi diem dat).
            if (dsMonAn != null && !dsMonAn.isEmpty()) {
                for (Map.Entry<Integer, Integer> e : dsMonAn.entrySet()) {
                    if (!ChiTietMonAnDAO.themChiTiet(conn, maHoaDon, e.getKey(),
                            e.getValue(), giaMonAn.get(e.getKey()))) {
                        throw new Exception("Khong luu duoc mon an");
                    }
                }
            }

            // 4. Xoa hold cua user o suat nay roi commit.
            xoaGiuCuaToi(conn, maSuatChieu, maTaiKhoan);
            conn.commit();
            return dsVe;

        } catch (Exception e) {
            // Loi -> rollback toan bo (khong tao hoa don/ve le).
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // Kiem tra ghe da co ve ban o suat nay chua (trong transaction).
    private static boolean daBan(Connection conn, int maSuatChieu, int maGhe)
            throws SQLException {
        // Ghe cua don da huy (DA_HUY) khong tinh la da ban (ghe duoc mo lai).
        String sql = "SELECT COUNT(*) FROM ve v JOIN hoa_don h "
                + "ON v.ma_hoa_don = h.ma_hoa_don "
                + "WHERE v.ma_suat_chieu = ? AND v.ma_ghe = ? "
                + "AND h.trang_thai_thanh_toan <> 'DA_HUY'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuatChieu);
            ps.setInt(2, maGhe);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // Lay gia goc (gia_ve) cua suat chieu.
    private static double layGiaVeSuat(Connection conn, int maSuatChieu)
            throws SQLException, Exception {
        String sql = "SELECT gia_ve FROM suat_chieu WHERE ma_suat_chieu = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuatChieu);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("gia_ve");
                }
            }
        }
        throw new Exception("Suat chieu khong ton tai");
    }

    // Lay loai ghe (THUONG/VIP/DOI) cua tung ma ghe: maGhe -> loaiGhe.
    // Chi nhan List<Integer> da parse san nen lap "?" theo so luong la an toan.
    private static Map<Integer, String> layLoaiGhe(Connection conn, List<Integer> dsMaGhe)
            throws SQLException {
        Map<Integer, String> map = new HashMap<>();
        StringBuilder sb = new StringBuilder(
                "SELECT ma_ghe, loai_ghe FROM ghe WHERE ma_ghe IN (");
        for (int i = 0; i < dsMaGhe.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append("?");
        }
        sb.append(")");
        try (PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < dsMaGhe.size(); i++) {
                ps.setInt(i + 1, dsMaGhe.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getInt("ma_ghe"), rs.getString("loai_ghe"));
                }
            }
        }
        return map;
    }

    // Xoa hold cua user o suat nay (trong transaction).
    private static void xoaGiuCuaToi(Connection conn, int maSuatChieu, int maTaiKhoan)
            throws SQLException {
        String sql = "DELETE FROM tam_giu_ghe WHERE ma_suat_chieu = ? AND ma_tai_khoan = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSuatChieu);
            ps.setInt(2, maTaiKhoan);
            ps.executeUpdate();
        }
    }
}
