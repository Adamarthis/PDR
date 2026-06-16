package server_pdr.transaction.schema;

public enum StringType {
    EQUALS, PARAM;

    public static StringType get(StringBuilder param) {
        if (param.charAt(0) == '{' && param.charAt(param.length() - 1) == '}') {
            param.deleteCharAt(param.length() - 1).deleteCharAt(0);

            return PARAM;
        }
        else {
            return EQUALS;
        }
    }

    public static boolean similar(String sub, String tar, StringType type) {
        switch (type) {
            case EQUALS -> {
                return sub.equals(tar);
            }
            case PARAM -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }
}
