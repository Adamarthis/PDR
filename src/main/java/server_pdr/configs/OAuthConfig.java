package server_pdr.configs;

import server_pdr.utils.ConfigUtils;

import java.io.IOException;
import java.util.Properties;

public class OAuthConfig {
    private static final Properties props;

    static {
        try {
            props = ConfigLoader.load("oauth_config.properties");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static String getClientId() {
        return ConfigUtils.resolveField(props.getProperty("oauth.client_id"));
    }

    public static String getClientSecret() {
        return ConfigUtils.resolveField(props.getProperty("oauth.client_secret"));
    }

    public static String getScope() {
        return ConfigUtils.resolveField(props.getProperty("oauth.scope"));
    }

    public static String getUrl() {
        return ConfigUtils.resolveField(props.getProperty("oauth.url"));
    }
}
