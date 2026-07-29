package server_pdr.utils.generator;

import java.security.SecureRandom;
import java.util.UUID;

public class GeneratorUtils {
    public static String generateUUID() {
        return UUID.randomUUID().toString();
    }

    public static String generateConfirmCode() {
        SecureRandom random = new SecureRandom();
        int code = random.nextInt(1000000);
        return String.format("%06d", code);
    }
}
