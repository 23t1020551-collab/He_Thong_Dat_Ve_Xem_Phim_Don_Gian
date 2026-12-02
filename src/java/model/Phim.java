// Model Phim: 1 dong trong bang phim.
// 2 field cuoi (soVeDaBan, doanhThu) chi dung cho trang thong ke,
// khong phai cot trong bang phim.
package model;

import java.sql.Date;

public class Phim {
    private int maPhim;
    private String tenPhim;
    private String theLoai;
    private int thoiLuong;            // Phut
    private String daoDien;
    private String dienVien;
    private String quocGia;
    private Date ngayKhoiChieu;
    private Integer gioiHanTuoi;      // Integer de cho phep null
    private String moTa;
    private String trailer;
    private String poster;
    private String trangThai;         // DANG_CHIEU / SAP_CHIEU / NGUNG_CHIEU

    // Chi dung cho thong ke
    private int soVeDaBan;
    private double doanhThu;

    public Phim() {
    }

    public int getMaPhim() { return maPhim; }
    public void setMaPhim(int maPhim) { this.maPhim = maPhim; }

    public String getTenPhim() { return tenPhim; }
    public void setTenPhim(String tenPhim) { this.tenPhim = tenPhim; }

    public String getTheLoai() { return theLoai; }
    public void setTheLoai(String theLoai) { this.theLoai = theLoai; }

    public int getThoiLuong() { return thoiLuong; }
    public void setThoiLuong(int thoiLuong) { this.thoiLuong = thoiLuong; }

    public String getDaoDien() { return daoDien; }
    public void setDaoDien(String daoDien) { this.daoDien = daoDien; }

    public String getDienVien() { return dienVien; }
    public void setDienVien(String dienVien) { this.dienVien = dienVien; }

    public String getQuocGia() { return quocGia; }
    public void setQuocGia(String quocGia) { this.quocGia = quocGia; }

    public Date getNgayKhoiChieu() { return ngayKhoiChieu; }
    public void setNgayKhoiChieu(Date ngayKhoiChieu) { this.ngayKhoiChieu = ngayKhoiChieu; }

    public Integer getGioiHanTuoi() { return gioiHanTuoi; }
    public void setGioiHanTuoi(Integer gioiHanTuoi) { this.gioiHanTuoi = gioiHanTuoi; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public String getTrailer() { return trailer; }
    public void setTrailer(String trailer) { this.trailer = trailer; }

    public String getPoster() { return poster; }
    public void setPoster(String poster) { this.poster = poster; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public int getSoVeDaBan() { return soVeDaBan; }
    public void setSoVeDaBan(int soVeDaBan) { this.soVeDaBan = soVeDaBan; }

    public double getDoanhThu() { return doanhThu; }
    public void setDoanhThu(double doanhThu) { this.doanhThu = doanhThu; }
}
