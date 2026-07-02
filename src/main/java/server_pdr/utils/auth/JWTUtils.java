package server_pdr.utils.auth;

import io.jsonwebtoken.*;
import server_pdr.database.dto.SessionDto;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

public class JWTUtils {
    public static String generate(String id, String role, long expireDelay, SecretKey secretKey) {
        return Jwts.builder()
                .subject(id)
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(expireDelay)))
                .claim("role", role)
                .signWith(secretKey)
                .compact();
    }

    //parse-метод
    public static SessionDto parse(String token, SecretKey secretKey) throws ExpiredJwtException, MalformedJwtException, IllegalArgumentException, JwtException {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return new SessionDto(claims.getSubject(), claims.get("role", String.class), claims.getIssuedAt().toInstant(), claims.getExpiration().toInstant());
    }

    public static boolean isValid(String token, SecretKey secretKey) {
        try {
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);

            return true;
        }
        catch (JwtException e) {
            return false;
        }
    }
}
