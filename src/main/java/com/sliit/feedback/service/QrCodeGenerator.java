package com.sliit.feedback.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;

/** Creates QR code PNG images for feedback links. */
@Service
public class QrCodeGenerator {

    /** Creates a generator that produces QR images without storing state. */
    public QrCodeGenerator() {
    }

    /** Encodes a feedback URL into a PNG image of the requested dimensions.
     * @param value feedback URL to encode
     * @param width image width in pixels
     * @param height image height in pixels
     * @return PNG image bytes
     * @throws IllegalArgumentException when the URL or dimensions are invalid
     * @throws IllegalStateException when the QR image cannot be generated
     */
    public byte[] toPng(String value, int width, int height) {
        if (value == null || value.isBlank() || width < 64 || height < 64 || width > 2048 || height > 2048) {
            throw new IllegalArgumentException("QR content and dimensions are invalid");
        }
        try {
            var matrix = new QRCodeWriter().encode(value, BarcodeFormat.QR_CODE, width, height,
                    Map.of(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M,
                            EncodeHintType.MARGIN, 2));
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", output);
            return output.toByteArray();
        } catch (WriterException | IOException exception) {
            throw new IllegalStateException("Could not create QR code image", exception);
        }
    }
}
