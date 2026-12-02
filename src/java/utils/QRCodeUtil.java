// Tien ich tao anh QR (dung cho QR ve).
// CAN 2 JAR ZXing them vao Libraries (xem README-DEMO-WORD.md):
//   zxing-core-3.5.3.jar + zxing-javase-3.5.3.jar (Maven Central).
// Neu chua them 2 jar nay thi project KHONG bien dich duoc
// (loi "package com.google.zxing does not exist").
package utils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

public class QRCodeUtil {

    // Tao anh QR PNG 300x300, muc sua loi M (chiu duoc mo/xuoc nhe),
    // tra ve mang byte PNG (khong luu file anh).
    public static byte[] toPng(String content) throws Exception {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 1);
        BitMatrix matrix = new QRCodeWriter().encode(
                content, BarcodeFormat.QR_CODE, 300, 300, hints);
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        }
    }
}
