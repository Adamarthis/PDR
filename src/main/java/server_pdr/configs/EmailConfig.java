package server_pdr.configs;

import server_pdr.utils.ConfigUtils;

import java.io.IOException;
import java.util.Properties;

public class EmailConfig {
    private static final Properties props;

    static {
        try {
            props = ConfigLoader.load("email_config.properties");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static String getFrom() {
        return ConfigUtils.resolveField(props.getProperty("server.mail.from"));
    }

    public static String getName() {
        return ConfigUtils.resolveField(props.getProperty("server.mail.name"));
    }

    public static String getPassword() {
        return ConfigUtils.resolveField(props.getProperty("server.mail.password"));
    }

    public static Properties getProperties() {
        return props;
    }
}
