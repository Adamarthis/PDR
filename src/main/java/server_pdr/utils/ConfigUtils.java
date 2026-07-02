package server_pdr.utils;

import server_pdr.server.exceptions.ConfigException;

public class ConfigUtils {
    public static String resolveField(String raw_field) {
        if (raw_field.startsWith("${") && raw_field.endsWith("}")) {
            String field = raw_field.substring(2, raw_field.length() - 1);

            String[] values = field.split(":", 2);

            switch (values.length) {
                case 1 -> {
                    return System.getenv(values[0]);
                }
                case 2 -> {
                    String value = System.getenv(values[0]);

                    if (value != null) {
                        return value;
                    }
                    else {
                        return values[1];
                    }
                }
                default -> throw new ConfigException("${...} able to contain only 1-2 params");
            }
        }
        else {
            return raw_field;
        }
    }
}
