package server_pdr.database.dto;

public record EmailConfirmationDto(String name, String email, long retryDelay, long expireDelay, int attempts) {
}