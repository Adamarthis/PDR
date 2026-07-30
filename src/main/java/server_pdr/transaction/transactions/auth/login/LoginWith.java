package server_pdr.transaction.transactions.auth.login;

public enum LoginWith {
    NAME("name"),
    EMAIL("email");

    private final String name;

    LoginWith(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
}
