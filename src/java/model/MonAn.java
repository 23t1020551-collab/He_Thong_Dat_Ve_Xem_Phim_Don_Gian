// Model MonAn: 1 dong trong bang mon_an (bap, nuoc, combo...).
// Chi ban cac mon co trang_thai = 1.
package model;

public class MonAn {
    private int maMonAn;
    private String tenMon;      // VD: Bap rang bo (Vua)
    private double gia;         // Gia ban 1 phan (VND)
    private int soLuong;        // Ton kho (hien chua tru kho khi dat)
    private String hinhAnh;     // Duong dan anh, co the null
    private String moTa;
    private int trangThai;      // 1 = dang ban, 0 = ngung ban

    public MonAn() {
    }

    public int getMaMonAn() { return maMonAn; }
    public void setMaMonAn(int maMonAn) { this.maMonAn = maMonAn; }

    public String getTenMon() { return tenMon; }
    public void setTenMon(String tenMon) { this.tenMon = tenMon; }

    public double getGia() { return gia; }
    public void setGia(double gia) { this.gia = gia; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }

    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public int getTrangThai() { return trangThai; }
    public void setTrangThai(int trangThai) { this.trangThai = trangThai; }
}
