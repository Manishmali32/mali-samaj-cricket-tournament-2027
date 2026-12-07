package com.malisamaj.tournament.service.image;

import com.malisamaj.tournament.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

/**
 * Checks an uploaded photograph: JPG/JPEG/PNG only, at most 2 MB, and the file CONTENT must really be
 * a JPEG or PNG (the name and content-type sent by the browser can be faked).
 */
@Component
public class ImageValidator {

    public static final long MAX_BYTES = 2L * 1024 * 1024;
    private static final int MIN_SIDE = 50;
    private static final int MAX_SIDE = 6000;

    public record ValidatedImage(byte[] data, String extension) {
    }

    public ValidatedImage validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw photoError("Profile photograph is required.");
        }
        if (file.getSize() > MAX_BYTES) {
            throw photoError("Photograph must be 2 MB or smaller.");
        }

        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        String type = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        boolean nameOk = name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png");
        boolean typeOk = type.equals("image/jpeg") || type.equals("image/jpg") || type.equals("image/png");
        if (!nameOk || !typeOk) {
            throw photoError("Photograph must be a JPG, JPEG or PNG file.");
        }

        byte[] data;
        try {
            data = file.getBytes();
        } catch (IOException e) {
            throw photoError("The photograph could not be read. Please try another file.");
        }

        String extension;
        if (isJpeg(data)) {
            extension = "jpg";
        } else if (isPng(data)) {
            extension = "png";
        } else {
            throw photoError("The file is not a valid JPG or PNG image.");
        }

        checkDimensions(data);
        return new ValidatedImage(data, extension);
    }

    /** Reads only the image size (not all pixels) so a tiny file cannot expand into a huge image in memory. */
    private void checkDimensions(byte[] data) {
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(data))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
            if (!readers.hasNext()) {
                throw photoError("The file is not a valid JPG or PNG image.");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(in);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width < MIN_SIDE || height < MIN_SIDE) {
                    throw photoError("The photograph is too small.");
                }
                if (width > MAX_SIDE || height > MAX_SIDE) {
                    throw photoError("The photograph dimensions are too large.");
                }
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw photoError("The file is not a valid JPG or PNG image.");
        }
    }

    private static boolean isJpeg(byte[] d) {
        return d.length > 3 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF;
    }

    private static boolean isPng(byte[] d) {
        return d.length > 8 && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G'
                && d[4] == 0x0D && d[5] == 0x0A && d[6] == 0x1A && d[7] == 0x0A;
    }

    private static ApiException photoError(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message, Map.of("photo", message));
    }
}
