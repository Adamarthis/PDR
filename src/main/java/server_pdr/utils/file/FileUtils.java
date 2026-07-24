package server_pdr.utils.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.regex.Pattern;

public class FileUtils {
    public static final String SAFE_FILENAME_PATTERN_STRING = "^[a-zA-Z0-9_\\-]{1,32}\\.(png|jpg|jpeg)$";

    private static final Pattern SAFE_FILENAME_PATTERN = Pattern.compile(SAFE_FILENAME_PATTERN_STRING);
    private static final Path ALLOWED_DIRECTORY_PATH = Paths.get("public/images").toAbsolutePath().normalize();

    public static void deleteFile(String fileName) throws IOException {
        Path path = resolvePath(ALLOWED_DIRECTORY_PATH, fileName);

        Files.deleteIfExists(path);
    }

    public static void saveBytes(String fileName, byte[] bytes) throws IOException {
        Path path = resolvePath(ALLOWED_DIRECTORY_PATH, fileName);

        Files.write(path, bytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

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