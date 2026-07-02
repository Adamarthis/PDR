package server_pdr.database.dto;

import java.time.Instant;

public record SessionDto (
        String id, String role, Instant issuedAt, Instant expireAt
) {
}