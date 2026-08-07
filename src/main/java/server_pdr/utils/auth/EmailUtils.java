package server_pdr.utils.auth;

public class EmailUtils {
    public static String extractName(String email) {
        return email.split("@", 2)[0];
    }
}
