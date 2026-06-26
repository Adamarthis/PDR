package server_pdr.utils.auth;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

public class JWTUtils {
    public static SecretKey secretKey;

    public static void setSecretKey(SecretKey secretKey) {
        JWTUtils.secretKey = secretKey;
    }

    public static String generateToken(Long id, String role, long expireDelay) {
        return Jwts.builder()
                .subject(id.toString())
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(expireDelay)))
                .claim("role", role)
                .signWith(secretKey)
                .compact();
    }

    //parse-метод

    public static boolean isValid(String token) {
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
