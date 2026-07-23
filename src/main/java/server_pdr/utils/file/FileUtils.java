package server_pdr.utils.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

public class FileUtils {
    private static final Pattern SAFE_FILENAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_\\-]{1,8}\\.(png|jpg|jpeg)$");
    private static final Path ALLOWED_DIRECTORY_PATH = Paths.get("public/images").toAbsolutePath().normalize();

    public static byte[] getBytes(String fileName) throws IOException {
        Path path = resolvePath(ALLOWED_DIRECTORY_PATH, fileName);

        return Files.readAllBytes(path);
    }

    public static boolean fileNameIsSafety(String fileName) {
        Path path = resolvePath(ALLOWED_DIRECTORY_PATH, fileName);

        return path.startsWith(ALLOWED_DIRECTORY_PATH);
    }

    public static boolean fileNameExists(String fileName) {
        Path path = resolvePath(ALLOWED_DIRECTORY_PATH, fileName);

        return path.toFile().exists();
    }

    public static boolean fileNameIsValid(String fileName) throws SecurityException {
        return fileName != null && SAFE_FILENAME_PATTERN.matcher(fileName).matches();
    }

    public static Path resolvePath(Path allowed, String fileName) {
        return allowed.resolve(fileName).normalize();
    }
}