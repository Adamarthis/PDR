package server_pdr.utils.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

public class FileUtils {
    private static final Pattern SAFE_FILENAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_\\-]{1,8}\\.(png|jpg|jpeg)$");
    private static final Path ALLOWED_DIRECTORY_PATH = Paths.get("public/images").toAbsolutePath().normalize();

    public static byte[] getBytes(String fileName) throws IOException {
        if (fileName == null || !SAFE_FILENAME_PATTERN.matcher(fileName).matches()) {
            throw new SecurityException();
        }

        Path path = ALLOWED_DIRECTORY_PATH.resolve(fileName).normalize();

        if (!path.startsWith(ALLOWED_DIRECTORY_PATH)) {
            throw new SecurityException();
        }

        return Files.readAllBytes(path);
    }
}