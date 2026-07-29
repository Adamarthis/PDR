package server_pdr.database.entity;

import java.time.Instant;

public class EmailConfirmation {
    private String email, name, password, code;
    private Instant retryAt, expireAt;
    private int attempts;

    public EmailConfirmation() {

    }

    public EmailConfirmation(String email, String name, String password, String code, Instant retryAt, Instant expireAt, int attempts) {
        this.email = email;
        this.name = name;
        this.password = password;
        this.code = code;
        this.retryAt = retryAt;
        this.expireAt = expireAt;
        this.attempts = attempts;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Instant getRetryAt() {
        return retryAt;
    }

    public void setRetryAt(Instant retryAt) {
        this.retryAt = retryAt;
    }

    public Instant getExpireAt() {
        return expireAt;
    }

    public void setExpireAt(Instant expireAt) {
        this.expireAt = expireAt;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public boolean isRetryable() {
        return Instant.now().isAfter(this.retryAt);
    }

    public boolean isNotExpired() {
        return Instant.now().isBefore(this.expireAt);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() +
                "[" +
                "email: " + email +
                ", name: " + name +
                ", password: " + password +
                ", code: " + code +
                ", retryAt: " + retryAt.toString() +
                ", expireAt: " + expireAt.toString() +
                ", attempts: " + attempts +
                "]";
    }
}