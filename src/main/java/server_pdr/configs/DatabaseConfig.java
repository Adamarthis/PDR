package server_pdr.configs;

import server_pdr.utils.ConfigUtils;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {
    private static final Properties properties;

    static {
        try {
            properties = ConfigLoader.load("database_config.properties");
        } catch (IOException e) {
            throw new RuntimeException(e);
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
