package com.sliit.feedback.service;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QrCodeGeneratorTest {

    @Test
    void generatedPngDecodesToTheOriginalFeedbackLink() throws Exception {
        String link = "http://localhost:8081/feedback/15?code=synthetic-code";
        byte[] png = new QrCodeGenerator().toPng(link, 300, 300);
        var image = ImageIO.read(new ByteArrayInputStream(png));
        var source = new BufferedImageLuminanceSource(image);
        var decoded = new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(source)));

        assertEquals(link, decoded.getText());
    }

    @Test
    void rejectsMissingContentAndTinyImages() {
        QrCodeGenerator generator = new QrCodeGenerator();
        assertThrows(IllegalArgumentException.class, () -> generator.toPng(" ", 200, 200));
        assertThrows(IllegalArgumentException.class, () -> generator.toPng("link", 32, 32));
    }
}
