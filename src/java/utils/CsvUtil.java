// Tien ich xuat file CSV mo bang Excel (khong can them thu vien ngoai).
// - Phan cach cac cot bang ';' vi Excel tieng Viet dung ';' lam dau
//   phan cach cot (dung ',' se don ca dong vao 1 cot).
// - Ghi ky tu BOM (\uFEFF) o dau file de Excel hien dung tieng Viet.
package utils;

import java.util.Locale;

public class CsvUtil {

    // Thoat 1 o CSV: neu chua ';', '"' hoac xuong dong thi boc trong "...",
    // dau '"' ben trong thi nhan doi.
    public static String esc(String s) {
        if (s == null) {
            return "";
        }
        if (s.contains(";") || s.contains("\"")
                || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    // So tien dang so nguyen (khong dau phan cach nhom) de Excel hieu la so.
    public static String tien(double v) {
        return String.format(Locale.US, "%.0f", v);
    }
}
