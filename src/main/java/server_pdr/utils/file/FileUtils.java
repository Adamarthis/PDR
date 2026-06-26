package server_pdr.utils.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

public class FileUtils {
    private static final Pattern SAFE_FILENAME = Pattern.compile("^[a-zA-Z0-9_\\-]{1,128}\\.(png|jpg|jpeg)$");
    public static final String allowed_directory;
    private static final Path ALLOWED_DIR_PATH;

    static {
        try {
            // "images/"? test
            Path base = Paths.get("images").toAbsolutePath().normalize();
            if (!Files.exists(base)) {
                Files.createDirectories(base);
            }
            ALLOWED_DIR_PATH = base.toRealPath(LinkOption.NOFOLLOW_LINKS);
            allowed_directory = ALLOWED_DIR_PATH.toString();
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to init image directory: " + e.getMessage());
        }
    }

    public static byte[] getBytes(String file_name) throws IOException {
        if (file_name == null || !SAFE_FILENAME.matcher(file_name).matches()) {
            throw new SecurityException("Invalid file name");
        }

        Path resolved = ALLOWED_DIR_PATH
                .resolve(file_name)
                .toRealPath(LinkOption.NOFOLLOW_LINKS);

        if (!resolved.startsWith(ALLOWED_DIR_PATH)) {
            throw new SecurityException("Path traversal blocked");
        }

        return Files.readAllBytes(resolved);
    }

    public static boolean isValidFileName(String name) {
        return name != null && SAFE_FILENAME.matcher(name).matches();
    }

    public static boolean existsInAllowedDir(String name) {
        try {
            Path resolved = ALLOWED_DIR_PATH.resolve(name).toRealPath(LinkOption.NOFOLLOW_LINKS);
            return resolved.startsWith(ALLOWED_DIR_PATH);
        } catch (IOException e) {
            return false;
        }
    }
}