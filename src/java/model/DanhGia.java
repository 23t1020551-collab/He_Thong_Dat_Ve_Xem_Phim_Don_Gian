// Model DanhGia: 1 dong bang danh_gia.
// hoTen (ten nguoi danh gia) khong phai cot trong bang, lay kem tu
// bang tai_khoan khi SELECT de JSP hien thi.
package model;

import java.sql.Timestamp;

public class DanhGia {
    private int maDanhGia;
    private int maPhim;
    private int maTaiKhoan;
    private int soSao;
    private String noiDung;
    private Timestamp ngayDanhGia;
    private String hoTen;

    public DanhGia() {
    }

    public int getMaDanhGia() { return maDanhGia; }
    public void setMaDanhGia(int maDanhGia) { this.maDanhGia = maDanhGia; }

    public int getMaPhim() { return maPhim; }
    public void setMaPhim(int maPhim) { this.maPhim = maPhim; }

    public int getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(int maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }

    public int getSoSao() { return soSao; }
    public void setSoSao(int soSao) { this.soSao = soSao; }

    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }

    public Timestamp getNgayDanhGia() { return ngayDanhGia; }
    public void setNgayDanhGia(Timestamp ngayDanhGia) { this.ngayDanhGia = ngayDanhGia; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
}
