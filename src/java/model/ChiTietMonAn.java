// Model ChiTietMonAn: 1 dong trong bang chi_tiet_mon_an,
// kem ten mon de hien thi (lay qua JOIN voi bang mon_an).
package model;

public class ChiTietMonAn {
    private int maChiTiet;
    private int maHoaDon;
    private int maMonAn;
    private String tenMon;
    private int soLuong;
    private double donGia;      // Gia 1 phan tai thoi diem dat

    public ChiTietMonAn() {
    }

    // Thanh tien cua dong nay = so luong x don gia.
    public double getThanhTien() {
        return soLuong * donGia;
    }

    public int getMaChiTiet() { return maChiTiet; }
    public void setMaChiTiet(int maChiTiet) { this.maChiTiet = maChiTiet; }

    public int getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(int maHoaDon) { this.maHoaDon = maHoaDon; }

    public int getMaMonAn() { return maMonAn; }
    public void setMaMonAn(int maMonAn) { this.maMonAn = maMonAn; }

    public String getTenMon() { return tenMon; }
    public void setTenMon(String tenMon) { this.tenMon = tenMon; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }

    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }
}
