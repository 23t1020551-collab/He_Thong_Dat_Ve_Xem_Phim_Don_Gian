// Model PhongChieu: 1 dong trong bang phong_chieu.
// tenRap lay qua JOIN voi rap_chieu, chi de hien thi.
package model;

public class PhongChieu {
    private int maPhong;
    private int maRap;
    private String tenPhong;
    private int sucChua;

    // Lay qua JOIN, chi de hien thi
    private String tenRap;

    public PhongChieu() {
    }

    public int getMaPhong() { return maPhong; }
    public void setMaPhong(int maPhong) { this.maPhong = maPhong; }

    public int getMaRap() { return maRap; }
    public void setMaRap(int maRap) { this.maRap = maRap; }

    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }

    public int getSucChua() { return sucChua; }
    public void setSucChua(int sucChua) { this.sucChua = sucChua; }

    public String getTenRap() { return tenRap; }
    public void setTenRap(String tenRap) { this.tenRap = tenRap; }
}
