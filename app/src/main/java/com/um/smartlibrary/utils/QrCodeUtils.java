package com.um.smartlibrary.utils;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

/**
 * ZXing QR code bitmap generation and zone payload parsing.
 */
public final class QrCodeUtils {

    public static final String ZONE_QR_PREFIX = "UM_LIB_ZONE:";

    private QrCodeUtils() {
    }

    public static Bitmap generateQrBitmap(String content, int sizePx) {
        if (content == null || content.trim().isEmpty()) {
            return null;
        }
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx);
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.parseColor("#1A1A1A") : Color.WHITE);
                }
            }
            return bitmap;
        } catch (WriterException e) {
            return null;
        }
    }

    /**
     * Parses a scanned QR string like {@code UM_LIB_ZONE:level1_quiet} into {@code level1_quiet}.
     * Also accepts bare zone IDs if scanned from a simple QR label.
     */
    public static String parseZoneIdFromQr(String rawQr) {
        if (rawQr == null) {
            return null;
        }
        String trimmed = rawQr.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.startsWith(ZONE_QR_PREFIX)) {
            String zoneId = trimmed.substring(ZONE_QR_PREFIX.length()).trim();
            return zoneId.isEmpty() ? null : zoneId;
        }
        return trimmed;
    }
}
