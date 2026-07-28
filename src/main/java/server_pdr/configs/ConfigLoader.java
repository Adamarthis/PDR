package server_pdr.configs;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {
    public static Properties load(String path) throws IOException {
        try (InputStream input = new FileInputStream(path)) {
            Properties props = new Properties();

            props.load(input);

            return props;
        }
    }
}
