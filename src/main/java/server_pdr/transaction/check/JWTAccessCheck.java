package server_pdr.transaction.check;

import io.jsonwebtoken.*;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpHeaders;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.response.HttpResponseUtils;

import javax.crypto.SecretKey;
import java.util.HashMap;

public class JWTAccessCheck implements Executable {
    private final SecretKey secretKey;

    public JWTAccessCheck(SecretKey secretKey) {
        this.secretKey = secretKey;
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        HttpHeaders headers = request.headers();

        String authorization = headers.get("Authorization");

        if (authorization == null || authorization.isEmpty()) {
            return HttpResponseUtils.createAccessDeniedResponse("Token is null");
        }

        if (!authorization.startsWith("Bearer ")) {
            return HttpResponseUtils.createAccessDeniedResponse("Token is invalid");
        }

        String token = authorization.split(" ")[1];

        try {
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);

            return null;
        } catch (ExpiredJwtException e) {
            return HttpResponseUtils.createUnauthorizedResponse("Token is expired");
        } catch (MalformedJwtException e) {
            return HttpResponseUtils.createUnauthorizedResponse("Token is malformed");
        }
    }
}
