package server_pdr.database.entity;

import java.time.Instant;

public class Session {
    private String sessionKey;
    private Long clientId;
    private String role;
    private Instant issuedAt;
    private Instant expireAt;
    private boolean revoked;

    public Session() {

    }

    public Session(String sessionKey, Long clientId, String role, Instant issuedAt, Instant expireAt, boolean revoked) {
        this.sessionKey = sessionKey;
        this.clientId = clientId;
        this.role = role;
        this.issuedAt = issuedAt;
        this.expireAt = expireAt;
        this.revoked = revoked;
    }

    public String getSessionKey() {
        return sessionKey;
    }

    public void setSessionKey(String sessionKey) {
        this.sessionKey = sessionKey;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(Instant issuedAt) {
        this.issuedAt = issuedAt;
    }

    public Instant getExpireAt() {
        return expireAt;
    }

    public void setExpireAt(Instant expireAt) {
        this.expireAt = expireAt;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }

    public boolean isValid() {
        return !revoked && Instant.now().isBefore(expireAt);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() +
                "[" +
                "session_key: " + sessionKey +
                ", client_id: " + clientId +
                ", issued_at: " + issuedAt +
                ", expire_at: " + expireAt +
                ", revoked: " + revoked +
                "]";
    }
}