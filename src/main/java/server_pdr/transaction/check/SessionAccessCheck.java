package server_pdr.transaction.check;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.entity.Session;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.server.exceptions.InvalidSessionException;
import server_pdr.server.exceptions.SessionExpiredException;
import server_pdr.transaction.Executable;
import server_pdr.utils.auth.SessionUtils;
import server_pdr.utils.http.ErrorResponseUtils;

import java.util.HashMap;

public class SessionAccessCheck implements Executable {
    private final Jdbi jdbi;

    public SessionAccessCheck(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String authorization = request.getHeader("Authorization");

        if (authorization == null || authorization.isEmpty()) {
            return ErrorResponseUtils.createUnauthorizedResponse("Session key is null", responseFactory);
        }

        if (!authorization.startsWith("Bearer ")) {
            return ErrorResponseUtils.createUnauthorizedResponse("Session key is invalid", responseFactory);
        }

        //String sessionKey = authorization.split(" ")[1];
        String sessionKey = authorization.substring(7).trim();

        try {
            Session session = SessionUtils.get(sessionKey, jdbi);

            params.put("client_id", session.getClientId().toString());
            params.put("client_role", session.getRole());

            return null;
        }
        catch (SessionExpiredException e) {
            return ErrorResponseUtils.createUnauthorizedResponse("Session key is expired", responseFactory);
        }
        catch (InvalidSessionException e) {
            return ErrorResponseUtils.createUnauthorizedResponse("Session key is invalid", responseFactory);
        }
    }
}
