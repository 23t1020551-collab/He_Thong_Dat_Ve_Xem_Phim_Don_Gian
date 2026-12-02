// Model Ghe: 1 dong trong bang ghe.
// LUU Y: ma_so_ghe BI TRUNG trong DB (A1 co 3 lan) nen ghe chi dinh
// danh bang ma_ghe (khoa chinh), khong bao gio dung ma_so_ghe lam key.
package model;

public class Ghe {
    private int maGhe;
    private int maPhong;
    private String maSoGhe;
    private String loaiGhe;           // THUONG / VIP / DOI

    public Ghe() {
    }

    public int getMaGhe() { return maGhe; }
    public void setMaGhe(int maGhe) { this.maGhe = maGhe; }

    public int getMaPhong() { return maPhong; }
    public void setMaPhong(int maPhong) { this.maPhong = maPhong; }

    public String getMaSoGhe() { return maSoGhe; }
    public void setMaSoGhe(String maSoGhe) { this.maSoGhe = maSoGhe; }

    public String getLoaiGhe() { return loaiGhe; }
    public void setLoaiGhe(String loaiGhe) { this.loaiGhe = loaiGhe; }
}
