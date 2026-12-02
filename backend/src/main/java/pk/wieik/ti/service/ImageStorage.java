package pk.wieik.ti.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

public final class ImageStorage {
    public static final String URL_PREFIX = "/api/images/";

    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp");
    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "jpg", "image/jpeg",
            "png", "image/png",
            "webp", "image/webp");
    private static final Pattern FILE_NAME = Pattern.compile("[0-9a-f-]{36}\\.(jpg|png|webp)");

    private final Path directory;

    public ImageStorage(Path directory) {
        this.directory = directory;
    }

    public String save(InputStream content, String contentType) {
        String extension = EXTENSIONS.get(normalizeType(contentType));
        if (extension == null) {
            throw new IllegalArgumentException("Dozwolone formaty zdjęcia: JPG, PNG i WEBP");
        }
        String fileName = UUID.randomUUID() + "." + extension;
        Path partial = directory.resolve(fileName + ".part");
        try {
            Files.createDirectories(directory);
            Files.copy(content, partial);
            Files.move(partial, directory.resolve(fileName), StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException ex) {
            try {
                Files.deleteIfExists(partial);
            } catch (IOException cleanup) {
                ex.addSuppressed(cleanup);
            }
            throw new UncheckedIOException("Nie udało się zapisać zdjęcia", ex);
        }
        return URL_PREFIX + fileName;
    }

    public void deleteIfStored(String url) {
        fileFor(url).ifPresent(file -> {
            try {
                Files.deleteIfExists(file);
            } catch (IOException ignored) {
            }
        });
    }

    public Optional<Path> find(String fileName) {
        return fileFor(URL_PREFIX + fileName).filter(Files::isRegularFile);
    }

    public static boolean isStored(String url) {
        return url != null && url.startsWith(URL_PREFIX);
    }

    public static String contentType(Path file) {
        String name = file.getFileName().toString();
        return CONTENT_TYPES.get(name.substring(name.lastIndexOf('.') + 1));
    }

    private static String normalizeType(String contentType) {
        if (contentType == null) {
            return null;
        }
        int parameters = contentType.indexOf(';');
        String type = parameters < 0 ? contentType : contentType.substring(0, parameters);
        return type.trim().toLowerCase(Locale.ROOT);
    }

    private Optional<Path> fileFor(String url) {
        if (url == null || !url.startsWith(URL_PREFIX)) {
            return Optional.empty();
        }
        String fileName = url.substring(URL_PREFIX.length());
        return FILE_NAME.matcher(fileName).matches()
                ? Optional.of(directory.resolve(fileName))
                : Optional.empty();
    }
}
