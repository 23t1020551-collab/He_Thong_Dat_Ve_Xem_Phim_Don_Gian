// Model RapChieu: 1 dong trong bang rap_chieu.
package model;

public class RapChieu {
    private int maRap;
    private String tenRap;
    private String diaChi;
    private String soDienThoai;

    public RapChieu() {
    }

    public int getMaRap() { return maRap; }
    public void setMaRap(int maRap) { this.maRap = maRap; }

    public String getTenRap() { return tenRap; }
    public void setTenRap(String tenRap) { this.tenRap = tenRap; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
}
