package com.lunea.util;

import com.lunea.exception.ValidationException;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

public final class ProductImageStorage {
    public static final int MAX_IMAGE_BYTES = 5 * 1024 * 1024;
    public static final int MAX_REQUEST_BYTES = MAX_IMAGE_BYTES + 64 * 1024;
    private static final Pattern FILE_NAME = Pattern.compile("[0-9a-f-]{36}\\.(jpg|png|webp)");
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};
    private final Path directory;

    public ProductImageStorage() {
        String configured = System.getenv("LUNEA_MEDIA_DIR");
        directory = (configured == null || configured.isBlank()
                ? Path.of(System.getProperty("catalina.base", System.getProperty("java.io.tmpdir")), "lunea-media")
                : Path.of(configured)).toAbsolutePath().normalize();
    }

    public Path save(Part image) throws IOException {
        if (image.getSize() == 0 || image.getSize() > MAX_IMAGE_BYTES) {
            throw invalid("Ảnh phải có dung lượng lớn hơn 0 và không quá 5 MB");
        }
        Path file = null;
        try (InputStream stream = image.getInputStream()) {
            byte[] header = stream.readNBytes(12);
            String extension = extension(header);
            if (extension == null) {
                throw invalid("Chỉ chấp nhận ảnh JPEG, PNG hoặc WebP");
            }
            Files.createDirectories(directory);
            file = Files.createFile(directory.resolve(UUID.randomUUID() + "." + extension));
            try (var output = Files.newOutputStream(file)) {
                output.write(header);
                stream.transferTo(output);
            }
            return file;
        } catch (IOException | RuntimeException failure) {
            if (file != null) {
                deleteFailedUpload(file, failure);
            }
            throw failure;
        }
    }

    public Path resolve(String filename) {
        return filename != null && FILE_NAME.matcher(filename).matches() ? directory.resolve(filename) : null;
    }

    public static void deleteFailedUpload(Path file, Throwable failure) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException cleanupFailure) {
            failure.addSuppressed(cleanupFailure);
        }
    }

    private static String extension(byte[] header) {
        if (header.length == 12 && (header[0] & 0xff) == 0xff && (header[1] & 0xff) == 0xd8
                && (header[2] & 0xff) == 0xff) {
            return "jpg";
        }
        if (header.length == 12 && Arrays.equals(header, 0, 8, PNG_SIGNATURE, 0, 8)) {
            return "png";
        }
        if (header.length == 12 && "RIFF".equals(new String(header, 0, 4, StandardCharsets.US_ASCII))
                && "WEBP".equals(new String(header, 8, 4, StandardCharsets.US_ASCII))) {
            return "webp";
        }
        return null;
    }

    private static ValidationException invalid(String message) {
        return new ValidationException(Map.of("image", message));
    }
}
