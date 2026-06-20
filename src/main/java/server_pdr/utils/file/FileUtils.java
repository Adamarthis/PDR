package server_pdr.utils.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileUtils {
    public static final String allowed_directory = Paths.get("images/").normalize().toAbsolutePath().toString();

    public static byte[] getBytes(String file_path, String file_name) throws IOException {
        Path imagePath = Paths.get(file_path, file_name);

        return Files.readAllBytes(imagePath);
    }
}
