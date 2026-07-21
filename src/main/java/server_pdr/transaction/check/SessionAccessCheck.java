package server_pdr.transaction.check;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpHeaders;
import org.jdbi.v3.core.Jdbi;
import server_pdr.database.entity.Session;
import server_pdr.server.exceptions.InvalidSessionException;
import server_pdr.server.exceptions.SessionExpiredException;
import server_pdr.transaction.Executable;
import server_pdr.utils.auth.SessionUtils;
import server_pdr.utils.http.NettyErrorResponseUtils;

import java.util.HashMap;

public class SessionAccessCheck implements Executable {
    private final Jdbi jdbi;

    public SessionAccessCheck(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        HttpHeaders headers = request.headers();

        String authorization = headers.get("Authorization");

        if (authorization == null || authorization.isEmpty()) {
            return NettyErrorResponseUtils.createUnauthorizedResponse("Session key is null");
        }

        if (!authorization.startsWith("Bearer ")) {
            return NettyErrorResponseUtils.createUnauthorizedResponse("Session key is invalid");
        }

        String sessionKey = authorization.split(" ")[1];

        try {
            Session session = SessionUtils.get(sessionKey, jdbi);

            params.put("client_id", session.getClientId().toString());
            params.put("client_role", session.getRole());

            return null;
        }
        catch (SessionExpiredException e) {
            return NettyErrorResponseUtils.createUnauthorizedResponse("Session key is expired");
        }
        catch (InvalidSessionException e) {
            return NettyErrorResponseUtils.createUnauthorizedResponse("Session key is invalid");
        }
    }
}
