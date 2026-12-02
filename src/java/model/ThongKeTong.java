// Model ThongKeTong: ket qua tong hop cho trang thong ke doanh thu
// (khong phai bang trong DB).
package model;

public class ThongKeTong {
    private double tongDoanhThu;
    private int tongVe;
    private int tongHoaDon;
    private int tongSuatChieu; // Tong so suat chieu (theo ngay_chieu, co loc phim/phong).

    public ThongKeTong() {
    }

    public double getTongDoanhThu() { return tongDoanhThu; }
    public void setTongDoanhThu(double tongDoanhThu) { this.tongDoanhThu = tongDoanhThu; }

    public int getTongVe() { return tongVe; }
    public void setTongVe(int tongVe) { this.tongVe = tongVe; }

    public int getTongHoaDon() { return tongHoaDon; }
    public void setTongHoaDon(int tongHoaDon) { this.tongHoaDon = tongHoaDon; }

    public int getTongSuatChieu() { return tongSuatChieu; }
    public void setTongSuatChieu(int tongSuatChieu) { this.tongSuatChieu = tongSuatChieu; }
}
