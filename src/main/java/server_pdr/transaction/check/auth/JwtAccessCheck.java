package server_pdr.transaction.check.auth;

import io.jsonwebtoken.*;
import server_pdr.database.dto.SessionDto;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.auth.JwtUtils;
import server_pdr.utils.http.ErrorResponseUtils;

import javax.crypto.SecretKey;
import java.util.HashMap;

public class JwtAccessCheck implements Executable {
    private final SecretKey secretKey;
    private final String idField, roleField;

    public JwtAccessCheck(String idField, String roleField, SecretKey secretKey) {
        this.idField = idField;
        this.roleField = roleField;
        this.secretKey = secretKey;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String authorization = request.getHeader("Authorization");

        if (authorization == null || authorization.isEmpty()) {
            return ErrorResponseUtils.createUnauthorizedResponse("Jwt token is null", responseFactory);
        }

        if (!authorization.startsWith("Bearer ")) {
            return ErrorResponseUtils.createUnauthorizedResponse("Jwt token is invalid", responseFactory);
        }

        //String token = authorization.split(" ")[1];
        String token = authorization.substring(7).trim();

        try {
            SessionDto sessionDto = JwtUtils.parse(token, secretKey);

            params.put(idField, sessionDto.id());
            params.put(roleField, sessionDto.role());

            return null;
        } catch (ExpiredJwtException e) {
            return ErrorResponseUtils.createUnauthorizedResponse("Jwt token is expired", responseFactory);
        } catch (MalformedJwtException e) {
            return ErrorResponseUtils.createUnauthorizedResponse("Jwt token is malformed", responseFactory);
        } catch (IllegalArgumentException e) {
            return ErrorResponseUtils.createUnauthorizedResponse("Jwt token or secret key isn't valid", responseFactory);
        } catch (JwtException e) {
            return ErrorResponseUtils.createUnauthorizedResponse("Unknown jwt token exception", responseFactory);
        }
    }
}
