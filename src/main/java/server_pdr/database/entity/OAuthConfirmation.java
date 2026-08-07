package server_pdr.database.entity;

import java.time.Instant;

public class OAuthConfirmation {
    private String state, redirectUri;
    private Instant expireAt;

    public OAuthConfirmation() {

    }

    public OAuthConfirmation(String state, String redirectUri, Instant expireAt) {
        this.state = state;
        this.redirectUri = redirectUri;
        this.expireAt = expireAt;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getRedirectUri() {
        return redirectUri;
    }

    public void setRedirectUri(String redirectUri) {
        this.redirectUri = redirectUri;
    }

    public Instant getExpireAt() {
        return expireAt;
    }

    public void setExpireAt(Instant expireAt) {
        this.expireAt = expireAt;
    }

    public boolean isExpired() {
        return Instant.now().isAfter(expireAt);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() +
                "[" +
                "state: " + state +
                ", redirectUri: " + redirectUri +
                ", expireAt: " + expireAt +
                "]";
    }
}