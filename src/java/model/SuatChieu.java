// Model SuatChieu: 1 dong trong bang suat_chieu.
// 3 field tenPhim/tenPhong/tenRap lay qua JOIN, chi de hien thi.
package model;

import java.sql.Date;
import java.sql.Time;

public class SuatChieu {
    private int maSuatChieu;
    private int maPhim;
    private int maPhong;
    private Date ngayChieu;
    private Time gioBatDau;
    private Time gioKetThuc;
    private double giaVe;

    // Lay qua JOIN, chi de hien thi
    private String tenPhim;
    private String tenPhong;
    private String tenRap;
    private String diaChi;

    public SuatChieu() {
    }

    public int getMaSuatChieu() { return maSuatChieu; }
    public void setMaSuatChieu(int maSuatChieu) { this.maSuatChieu = maSuatChieu; }

    public int getMaPhim() { return maPhim; }
    public void setMaPhim(int maPhim) { this.maPhim = maPhim; }

    public int getMaPhong() { return maPhong; }
    public void setMaPhong(int maPhong) { this.maPhong = maPhong; }

    public Date getNgayChieu() { return ngayChieu; }
    public void setNgayChieu(Date ngayChieu) { this.ngayChieu = ngayChieu; }

    public Time getGioBatDau() { return gioBatDau; }
    public void setGioBatDau(Time gioBatDau) { this.gioBatDau = gioBatDau; }

    public Time getGioKetThuc() { return gioKetThuc; }
    public void setGioKetThuc(Time gioKetThuc) { this.gioKetThuc = gioKetThuc; }

    public double getGiaVe() { return giaVe; }
    public void setGiaVe(double giaVe) { this.giaVe = giaVe; }

    public String getTenPhim() { return tenPhim; }
    public void setTenPhim(String tenPhim) { this.tenPhim = tenPhim; }

    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }

    public String getTenRap() { return tenRap; }
    public void setTenRap(String tenRap) { this.tenRap = tenRap; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
}
