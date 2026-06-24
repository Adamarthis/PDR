package server_pdr.utils.file;

import java.io.IOException;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileUtils {
    public static final String allowed_directory;

    static {
        try {
            Path base = Paths.get("images/");
            if (!Files.exists(base)) {
                Files.createDirectories(base);
            }
            allowed_directory = base.toAbsolutePath().normalize().toString();
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to init base directory/: " + e.getMessage());
        }
    }

    public static byte[] getBytes(String file_path, String file_name) throws IOException {
        if (file_name == null || file_name.contains("..") || file_name.contains("/") || file_name.contains("\\")) {
            throw new SecurityException("Dangerous file name detected.");
        }

        Path targetPath = Paths.get(file_path, file_name).toAbsolutePath().normalize();

        Path realTargetPath;
        try {
            realTargetPath = targetPath.toRealPath(LinkOption.NOFOLLOW_LINKS);
        } catch (IOException e) {
            throw new FileNotFoundException("Requested file does not exist: " + file_name);
        }

        Path allowedPath = Paths.get(allowed_directory);
        if (!realTargetPath.startsWith(allowedPath)) {
            throw new SecurityException("Directory traversal blocked");
        }

        return Files.readAllBytes(realTargetPath);
    }
}