// Model DoanhThuTheoPhim: 1 dong ket qua thong ke doanh thu theo phim
// (khong phai bang trong DB).
package model;

public class DoanhThuTheoPhim {
    private int maPhim;
    private String tenPhim;
    private int soVe;
    private double doanhThu;

    public DoanhThuTheoPhim() {
    }

    public int getMaPhim() { return maPhim; }
    public void setMaPhim(int maPhim) { this.maPhim = maPhim; }

    public String getTenPhim() { return tenPhim; }
    public void setTenPhim(String tenPhim) { this.tenPhim = tenPhim; }

    public int getSoVe() { return soVe; }
    public void setSoVe(int soVe) { this.soVe = soVe; }

    public double getDoanhThu() { return doanhThu; }
    public void setDoanhThu(double doanhThu) { this.doanhThu = doanhThu; }
}
