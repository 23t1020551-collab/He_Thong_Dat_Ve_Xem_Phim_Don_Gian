// Model TamGiuGhe: 1 dong trong bang tam_giu_ghe
// (ghe dang duoc giu tam trong 5 phut khi chon ghe).
package model;

import java.sql.Timestamp;

public class TamGiuGhe {
    private int maTamGiu;
    private int maSuatChieu;
    private int maGhe;
    private int maTaiKhoan;
    private Timestamp thoiGianHetHan;
    private Timestamp ngayTao;

    public TamGiuGhe() {
    }

    public int getMaTamGiu() { return maTamGiu; }
    public void setMaTamGiu(int maTamGiu) { this.maTamGiu = maTamGiu; }

    public int getMaSuatChieu() { return maSuatChieu; }
    public void setMaSuatChieu(int maSuatChieu) { this.maSuatChieu = maSuatChieu; }

    public int getMaGhe() { return maGhe; }
    public void setMaGhe(int maGhe) { this.maGhe = maGhe; }

    public int getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(int maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }

    public Timestamp getThoiGianHetHan() { return thoiGianHetHan; }
    public void setThoiGianHetHan(Timestamp thoiGianHetHan) { this.thoiGianHetHan = thoiGianHetHan; }

    public Timestamp getNgayTao() { return ngayTao; }
    public void setNgayTao(Timestamp ngayTao) { this.ngayTao = ngayTao; }
}
