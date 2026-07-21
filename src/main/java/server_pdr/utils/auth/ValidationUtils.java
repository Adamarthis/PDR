package server_pdr.utils.auth;

import server_pdr.database.Role;

import java.util.regex.Pattern;

public class ValidationUtils {
    public static final String NAME_PATTERN = "^[a-zA-Z0-9_\\-]{4,32}$";
    public static final String PASSWORD_PATTERN = "^[A-Za-z0-9_\\-!@#$%^&*()+={}\\[\\]|\\\\:;\"'<>,.?/~`]{6,32}$";

    private static final Pattern NAME_VALIDATOR = Pattern.compile(NAME_PATTERN);
    private static final Pattern PASSWORD_VALIDATOR = Pattern.compile(PASSWORD_PATTERN);

    public static boolean nameIsValid(String name) {
        return NAME_VALIDATOR.matcher(name).matches();
    }

    public static boolean passwordIsValid(String password) {
        return PASSWORD_VALIDATOR.matcher(password).matches();
    }


    public static boolean roleIsValid(String role) {
        return Role.nameToRole(role) != null;
    }
}
