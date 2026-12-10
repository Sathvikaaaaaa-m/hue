package com.hue.huepro.storage;

import com.hue.huepro.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImageProcessorTest {

    private final ImageProcessor processor = new ImageProcessor();

    private byte[] image(int width, int height, int rgb, String format) throws IOException {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                img.setRGB(x, y, rgb);
            }
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, format, out);
        return out.toByteArray();
    }

    @Test
    void keepsPngAndReadsTheDominantColour() throws IOException {
        ImageProcessor.Processed result = processor.process(image(100, 50, 0xFF0000, "png"));

        assertEquals("png", result.extension());
        assertEquals(100, result.width());
        assertEquals(50, result.height());
        assertTrue(Integer.parseInt(result.color().substring(1, 3), 16) > 0xF0, "red channel should be high");
        assertTrue(Integer.parseInt(result.color().substring(3, 5), 16) < 0x10, "green channel should be low");
    }

    @Test
    void jpegInputStaysJpeg() throws IOException {
        ImageProcessor.Processed result = processor.process(image(64, 64, 0x2255AA, "jpg"));

        assertEquals("jpg", result.extension());
    }

    @Test
    void shrinksLargeImagesToTheOutputLimit() throws IOException {
        ImageProcessor.Processed result = processor.process(image(2400, 1200, 0x808080, "png"));

        assertEquals(1600, result.width());
        assertEquals(800, result.height());
    }

    @Test
    void rejectsBytesThatAreNotAnImage() {
        assertThrows(BadRequestException.class, () -> processor.process("not an image".getBytes()));
    }

    @Test
    void rejectsFormatsOtherThanJpegAndPng() throws IOException {
        assertThrows(BadRequestException.class, () -> processor.process(image(10, 10, 0x00FF00, "gif")));
    }

    @Test
    void rejectsImagesWithAnExcessiveSide() throws IOException {
        assertThrows(BadRequestException.class, () -> processor.process(image(9000, 1, 0x000000, "png")));
    }
    @Test
    void rejectsImagesExceedingTotalPixelLimit() throws IOException {
    byte[] oversized = image(
            4100, 4000, 0x000000, "png"
    );

    assertThrows(
            BadRequestException.class,
            () -> processor.process(oversized)
    );
    }
}