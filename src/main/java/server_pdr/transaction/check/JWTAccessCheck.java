package server_pdr.transaction.check;

import io.jsonwebtoken.*;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpHeaders;
import server_pdr.database.dto.SessionDto;
import server_pdr.transaction.Executable;
import server_pdr.utils.auth.JWTUtils;
import server_pdr.utils.http.NettyErrorResponseUtils;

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
            return NettyErrorResponseUtils.createUnauthorizedResponse("Token is null");
        }

        if (!authorization.startsWith("Bearer ")) {
            return NettyErrorResponseUtils.createUnauthorizedResponse("Token is invalid");
        }

        String token = authorization.split(" ")[1];

        try {
            SessionDto sessionDto = JWTUtils.parse(token, secretKey);

            params.put("client_id", sessionDto.id());
            params.put("client_role", sessionDto.role());

            return null;
        } catch (ExpiredJwtException e) {
            return NettyErrorResponseUtils.createUnauthorizedResponse("Token is expired");
        } catch (MalformedJwtException e) {
            return NettyErrorResponseUtils.createUnauthorizedResponse("Token is malformed");
        } catch (IllegalArgumentException e) {
            return NettyErrorResponseUtils.createUnauthorizedResponse("Token or secret key isn't valid");
        } catch (JwtException e) {
            return NettyErrorResponseUtils.createUnauthorizedResponse("Unknown token exception");
        }
    }
}
