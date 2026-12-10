package com.hue.huepro.storage;

import com.hue.huepro.exception.BadRequestException;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;

/**
 * Turns an uploaded file into a safe, web-sized image. The bytes are decoded and
 * re-encoded, so anything that is not a real JPEG or PNG is rejected and camera
 * metadata (including GPS) is dropped. EXIF orientation is applied while doing it.
 */
@Component
public class ImageProcessor {

    private static final int MAX_OUTPUT_SIDE = 1600;
    private static final int MAX_SOURCE_SIDE = 8000;
    private static final long MAX_SOURCE_PIXELS = 16_000_000L;

    static {
        ImageIO.setUseCache(false); // keep decoding in memory, no temp files
    }

    public record Processed(byte[] bytes, String extension, int width, int height, String color) {}

    private record Info(String format, int width, int height) {}

    public Processed process(byte[] source) {
        Info info = inspect(source);

        // Checked before decoding any pixels, so a huge image cannot exhaust memory
        if (info.width() > MAX_SOURCE_SIDE || info.height() > MAX_SOURCE_SIDE
                || (long) info.width() * info.height() > MAX_SOURCE_PIXELS) {
            throw new BadRequestException("That image is too large. Maximum 16 megapixels "
        + "and 8000 pixels per side.");
        }

        String extension = info.format().equals("png") ? "png" : "jpg";

        try {
            Thumbnails.Builder<? extends InputStream> builder =
                    Thumbnails.of(new ByteArrayInputStream(source));
            if (Math.max(info.width(), info.height()) > MAX_OUTPUT_SIDE) {
                builder.size(MAX_OUTPUT_SIDE, MAX_OUTPUT_SIDE);
            } else {
                builder.scale(1.0);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            builder.outputFormat(extension).outputQuality(0.85).toOutputStream(out);
            byte[] result = out.toByteArray();

            Info finalInfo = inspect(result);
            return new Processed(result, extension, finalInfo.width(), finalInfo.height(), averageColour(result));
        } catch (IOException | RuntimeException e) {
            throw new BadRequestException("Could not read that image. Try a different file.");
        }
    }

    // Reads the format and size from the file header without decoding pixel data
    private Info inspect(byte[] bytes) {
        try (ImageInputStream stream = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            if (stream == null) {
                throw new BadRequestException("That file is not a supported image.");
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) {
                throw new BadRequestException("Only JPEG and PNG images are supported.");
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(stream);
                String format = reader.getFormatName().toLowerCase();
                if (!format.equals("jpeg") && !format.equals("png")) {
                    throw new BadRequestException("Only JPEG and PNG images are supported.");
                }
                return new Info(format, reader.getWidth(0), reader.getHeight(0));
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new BadRequestException("Could not read that image. Try a different file.");
        }
    }

    // Average colour of a 24 x 24 copy, stored so the mood engine can use uploads too
    private String averageColour(byte[] bytes) throws IOException {
        BufferedImage tiny = Thumbnails.of(new ByteArrayInputStream(bytes))
                .forceSize(24, 24)
                .asBufferedImage();

        long r = 0;
        long g = 0;
        long b = 0;
        int pixels = tiny.getWidth() * tiny.getHeight();

        for (int y = 0; y < tiny.getHeight(); y++) {
            for (int x = 0; x < tiny.getWidth(); x++) {
                int rgb = tiny.getRGB(x, y);
                r += (rgb >> 16) & 0xFF;
                g += (rgb >> 8) & 0xFF;
                b += rgb & 0xFF;
            }
        }

        return String.format("#%02x%02x%02x", r / pixels, g / pixels, b / pixels);
    }
}