// Model MaGiamGia: 1 dong trong bang ma_giam_gia (ma khuyen mai).
// Chi dung de quan tri danh sach ma; viec ap dung ma khi thanh toan
// chua lam (hoa_don.ma_khuyen_mai hien chua duoc ghi).
package model;

import java.sql.Date;

public class MaGiamGia {
    private int maKhuyenMai;
    private String maCode;            // VD: GIAM10 (UNIQUE)
    private int phanTramGiam;         // VD: 10 = giam 10%
    private double giaTriDonToiThieu; // Don hang toi thieu moi duoc dung ma
    private int soLuong;              // So luot con dung duoc
    private Date ngayBatDau;
    private Date ngayKetThuc;
    private int trangThai;            // 1 = dang ap dung, 0 = da tat

    public MaGiamGia() {
    }

    public int getMaKhuyenMai() { return maKhuyenMai; }
    public void setMaKhuyenMai(int maKhuyenMai) { this.maKhuyenMai = maKhuyenMai; }

    public String getMaCode() { return maCode; }
    public void setMaCode(String maCode) { this.maCode = maCode; }

    public int getPhanTramGiam() { return phanTramGiam; }
    public void setPhanTramGiam(int phanTramGiam) { this.phanTramGiam = phanTramGiam; }

    public double getGiaTriDonToiThieu() { return giaTriDonToiThieu; }
    public void setGiaTriDonToiThieu(double giaTriDonToiThieu) { this.giaTriDonToiThieu = giaTriDonToiThieu; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }

    public Date getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(Date ngayBatDau) { this.ngayBatDau = ngayBatDau; }

    public Date getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(Date ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }

    public int getTrangThai() { return trangThai; }
    public void setTrangThai(int trangThai) { this.trangThai = trangThai; }
}
