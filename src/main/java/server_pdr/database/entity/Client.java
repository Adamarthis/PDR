package server_pdr.database.entity;

import java.time.Instant;

public class Client {
    private int id;
    private String name, password, role;
    private Instant signup_date;

    public Client() {

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Instant getSignup_date() {
        return signup_date;
    }

    public void setSignup_date(Instant signup_date) {
        this.signup_date = signup_date;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() +
                "[" +
                "id: " + id +
                ", name: " + name +
                ", password: " + password +
                ", role: " + role +
                ", signup_date: " + signup_date +
                "]";
    }
}
