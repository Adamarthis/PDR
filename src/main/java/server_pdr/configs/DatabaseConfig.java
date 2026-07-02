package server_pdr.configs;

import server_pdr.utils.ConfigUtils;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = new FileInputStream("database_config.properties")) {
            properties.load(input);
        } catch (IOException ex) {
            System.err.println(ex.getMessage());
            System.exit(1);
        }
    }

    public static String getDbUrl() {
        return ConfigUtils.resolveField(properties.getProperty("db.url"));
    }

    public static String getDbUser() {
        return ConfigUtils.resolveField(properties.getProperty("db.user"));
    }

    public static String getDbPassword() {
        return ConfigUtils.resolveField(properties.getProperty("db.password"));
    }
}
