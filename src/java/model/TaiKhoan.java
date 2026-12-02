// Model TaiKhoan: 1 dong trong bang tai_khoan (tai khoan nguoi dung).
package model;

import java.sql.Date;
import java.sql.Timestamp;

public class TaiKhoan {
    private int maTaiKhoan;
    private String hoTen;
    private String email;
    private String soDienThoai;
    private String matKhau;          // Mat khau dang luu PLAINTEXT trong DB
    private String gioiTinh;         // NAM / NU / KHAC
    private Date ngaySinh;
    private String vaiTro;           // ADMIN / KHACH_HANG
    private int trangThai;           // 1: hoat dong, 0: khoa
    private Timestamp ngayTao;

    public TaiKhoan() {
    }

    public int getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(int maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }

    public Date getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(Date ngaySinh) { this.ngaySinh = ngaySinh; }

    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }

    public int getTrangThai() { return trangThai; }
    public void setTrangThai(int trangThai) { this.trangThai = trangThai; }

    public Timestamp getNgayTao() { return ngayTao; }
    public void setNgayTao(Timestamp ngayTao) { this.ngayTao = ngayTao; }
}
