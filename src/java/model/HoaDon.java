// Model HoaDon: 1 dong trong bang hoa_don.
// hoTenKhach/soDienThoaiKhach/soLuongVe lay qua JOIN, chi de hien thi admin.
package model;

import java.sql.Timestamp;

public class HoaDon {
    private int maHoaDon;
    private int maTaiKhoan;
    private Integer maKhuyenMai;      // Integer de cho phep null
    private Timestamp ngayDat;
    private double tongTien;
    private String phuongThucThanhToan;
    private String trangThaiThanhToan; // CHO_THANH_TOAN / DA_THANH_TOAN / THAT_BAI / DA_HUY

    // Lay qua JOIN, chi de hien thi
    private String hoTenKhach;
    private String soDienThoaiKhach;
    private int soLuongVe;

    public HoaDon() {
    }

    public int getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(int maHoaDon) { this.maHoaDon = maHoaDon; }

    public int getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(int maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }

    public Integer getMaKhuyenMai() { return maKhuyenMai; }
    public void setMaKhuyenMai(Integer maKhuyenMai) { this.maKhuyenMai = maKhuyenMai; }

    public Timestamp getNgayDat() { return ngayDat; }
    public void setNgayDat(Timestamp ngayDat) { this.ngayDat = ngayDat; }

    public double getTongTien() { return tongTien; }
    public void setTongTien(double tongTien) { this.tongTien = tongTien; }

    public String getPhuongThucThanhToan() { return phuongThucThanhToan; }
    public void setPhuongThucThanhToan(String phuongThucThanhToan) { this.phuongThucThanhToan = phuongThucThanhToan; }

    public String getTrangThaiThanhToan() { return trangThaiThanhToan; }
    public void setTrangThaiThanhToan(String trangThaiThanhToan) { this.trangThaiThanhToan = trangThaiThanhToan; }

    public String getHoTenKhach() { return hoTenKhach; }
    public void setHoTenKhach(String hoTenKhach) { this.hoTenKhach = hoTenKhach; }

    public String getSoDienThoaiKhach() { return soDienThoaiKhach; }
    public void setSoDienThoaiKhach(String soDienThoaiKhach) { this.soDienThoaiKhach = soDienThoaiKhach; }

    public int getSoLuongVe() { return soLuongVe; }
    public void setSoLuongVe(int soLuongVe) { this.soLuongVe = soLuongVe; }
}
