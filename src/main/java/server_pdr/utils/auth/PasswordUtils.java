package server_pdr.utils.auth;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtils {
    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public static String hash(String password, int log_rounds) {
        return BCrypt.hashpw(password, BCrypt.gensalt(log_rounds));
    }

    public static boolean check(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }
}
