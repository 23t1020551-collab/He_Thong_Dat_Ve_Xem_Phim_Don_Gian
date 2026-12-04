// Model DoanhThuTheoSuat: 1 dong ket qua thong ke doanh so theo tung suat chieu
// (khong phai bang trong DB). Suat chua ban ve nao van co soVe = 0,
// doanhThu = 0 (nho LEFT JOIN o DAO).
package model;

import java.sql.Date;
import java.sql.Time;

public class DoanhThuTheoSuat {
    private int maSuatChieu;
    private String tenPhim;
    private Date ngayChieu;
    private Time gioBatDau;
    private String tenPhong;
    private String tenRap;
    private int soVe;
    private double doanhThu;

    public DoanhThuTheoSuat() {
    }

    public int getMaSuatChieu() { return maSuatChieu; }
    public void setMaSuatChieu(int maSuatChieu) { this.maSuatChieu = maSuatChieu; }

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

    public int getSoVe() { return soVe; }
    public void setSoVe(int soVe) { this.soVe = soVe; }

    public double getDoanhThu() { return doanhThu; }
    public void setDoanhThu(double doanhThu) { this.doanhThu = doanhThu; }
}
