package server_pdr.database;

public enum Role {
    CLIENT(1, "client"),
    ADMIN(2, "admin");

    private final int accessLevel;
    private final String name;

    Role(int accessLevel, String name) {
        this.accessLevel = accessLevel;
        this.name = name;
    }

    public int getAccessLevel() {
        return this.accessLevel;
    }

    public String getName() {
        return name;
    }

    public static Role nameToRole(String name) {
        for (Role role : values()) {
            if (role.getName().equals(name)) {
                return role;
            }
        }

        return null;
    }
}
