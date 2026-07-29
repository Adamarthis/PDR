package server_pdr.database.entity;

import java.time.Instant;

public class Client {
    private int id;
    private String name, password, role;
    private Instant signupDate;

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

    public Instant getSignupDate() {
        return signupDate;
    }

    public void setSignupDate(Instant signupDate) {
        this.signupDate = signupDate;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() +
                "[" +
                "id: " + id +
                ", name: " + name +
                ", password: " + password +
                ", role: " + role +
                ", signup_date: " + signupDate +
                "]";
    }
}
