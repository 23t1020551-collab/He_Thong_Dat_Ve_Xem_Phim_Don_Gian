/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utils;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBContext {

    // Cau hinh DB doc tu bien moi truong (khi deploy len host),
    // khong co bien moi truong thi dung cau hinh localhost cu (chay may minh).
    // - JDBC_URL: vi du jdbc:mysql://localhost:3306/dat_ve_xem_phim
    //   (len TiDB Cloud thi dang jdbc:mysql://<host>:4000/dat_ve_xem_phim?sslMode=REQUIRED)
    // - DB_USER / DB_PASSWORD: tai khoan DB tren host.
    // Mat khau KHONG ghi cung trong code — dat o bien moi truong cua host.
    private static final String URL =
            env("JDBC_URL", "jdbc:mysql://localhost:3306/dat_ve_xem_phim");

    private static final String USER = env("DB_USER", "root");

    private static final String PASSWORD = env("DB_PASSWORD", "");

    // Doc bien moi truong, trong hoac khong co thi dung gia tri mac dinh.
    private static String env(String ten, String macDinh) {
        String v = System.getenv(ten);
        return (v == null || v.isBlank()) ? macDinh : v;
    }

    public static Connection getConnection() {

        try {

            Class.forName(
                    "com.mysql.cj.jdbc.Driver"
            );

            return DriverManager.getConnection(
                    URL,
                    USER,
                    PASSWORD
            );

        } catch (Exception e) {

            e.printStackTrace();
        }

        return null;
    }
}