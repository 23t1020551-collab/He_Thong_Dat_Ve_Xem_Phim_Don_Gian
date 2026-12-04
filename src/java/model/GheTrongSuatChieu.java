// Model GheTrongSuatChieu: 1 dong ket qua thong ke ghe trong theo suat chieu
// (khong phai bang trong DB). tongGhe = so ghe cua phong, daBan = so ve
// da thanh toan cua suat, conTrong = tongGhe - daBan (tinh o DAO khi map).
package model;

import java.sql.Date;
import java.sql.Time;

public class GheTrongSuatChieu {
    private int maSuatChieu;
    private String tenPhim;
    private Date ngayChieu;
    private Time gioBatDau;
    private String tenPhong;
    private String tenRap;
    private int tongGhe;
    private int daBan;
    private int conTrong;

    public GheTrongSuatChieu() {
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

    public int getTongGhe() { return tongGhe; }
    public void setTongGhe(int tongGhe) { this.tongGhe = tongGhe; }

    public int getDaBan() { return daBan; }
    public void setDaBan(int daBan) { this.daBan = daBan; }

    public int getConTrong() { return conTrong; }
    public void setConTrong(int conTrong) { this.conTrong = conTrong; }
}
