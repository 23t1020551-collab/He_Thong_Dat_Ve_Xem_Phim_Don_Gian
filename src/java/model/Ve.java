// Model Ve: 1 dong trong bang ve.
// Cot ma QR trong DB ten la ma_ve_qr (khong phai ma_qr).
// Cac field con lai lay qua JOIN, chi de hien thi chi tiet ve / lich su.
package model;

import java.sql.Date;
import java.sql.Time;

public class Ve {
    private int maVe;
    private int maHoaDon;
    private int maSuatChieu;
    private int maGhe;
    private String maVeQr;            // UUID, luu vao cot ve.ma_ve_qr
    private double giaVe;

    // Lay qua JOIN, chi de hien thi
    private String tenPhim;
    private Date ngayChieu;
    private Time gioBatDau;
    private String tenPhong;
    private String tenRap;
    private String diaChiRap;
    private String maSoGhe;
    private String loaiGhe;
    private String hoTenKhach;
    private String soDienThoaiKhach;
    private String trangThaiThanhToan; // Trang thai cua hoa don chua ve nay.

    public Ve() {
    }

    public int getMaVe() { return maVe; }
    public void setMaVe(int maVe) { this.maVe = maVe; }

    public int getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(int maHoaDon) { this.maHoaDon = maHoaDon; }

    public int getMaSuatChieu() { return maSuatChieu; }
    public void setMaSuatChieu(int maSuatChieu) { this.maSuatChieu = maSuatChieu; }

    public int getMaGhe() { return maGhe; }
    public void setMaGhe(int maGhe) { this.maGhe = maGhe; }

    public String getMaVeQr() { return maVeQr; }
    public void setMaVeQr(String maVeQr) { this.maVeQr = maVeQr; }

    public double getGiaVe() { return giaVe; }
    public void setGiaVe(double giaVe) { this.giaVe = giaVe; }

    public String getTenPhim() { return tenPhim; }
    public void setTenPhim(String tenPhim) { this.tenPhim = tenPhim; }

    public Date getNgayChieu() { return ngayChieu; }
    public void setNgayChieu(Date ngayChieu) { this.ngayChieu = ngayChieu; }

    public Time getGioBatDau() { return gioBatDau; }
    public void setGioBatDau(Time gioBatDau) { this.gioBatDau = gioBatDau; }

    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }

    public String getTenRap() { return tenRap; }
    public void setTenRap(String tenRap) { this.tenRap = tenRap; }

    public String getDiaChiRap() { return diaChiRap; }
    public void setDiaChiRap(String diaChiRap) { this.diaChiRap = diaChiRap; }

    public String getMaSoGhe() { return maSoGhe; }
    public void setMaSoGhe(String maSoGhe) { this.maSoGhe = maSoGhe; }

    public String getLoaiGhe() { return loaiGhe; }
    public void setLoaiGhe(String loaiGhe) { this.loaiGhe = loaiGhe; }

    public String getHoTenKhach() { return hoTenKhach; }
    public void setHoTenKhach(String hoTenKhach) { this.hoTenKhach = hoTenKhach; }

    public String getSoDienThoaiKhach() { return soDienThoaiKhach; }
    public void setSoDienThoaiKhach(String soDienThoaiKhach) { this.soDienThoaiKhach = soDienThoaiKhach; }

    public String getTrangThaiThanhToan() { return trangThaiThanhToan; }
    public void setTrangThaiThanhToan(String trangThaiThanhToan) { this.trangThaiThanhToan = trangThaiThanhToan; }
}
