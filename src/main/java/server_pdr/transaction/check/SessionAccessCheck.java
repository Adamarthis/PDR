package server_pdr.transaction.check;

import io.jsonwebtoken.*;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpHeaders;
import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.SessionDao;
import server_pdr.database.entity.Session;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.response.HttpResponseUtils;

import javax.crypto.SecretKey;
import java.util.HashMap;
import java.util.Optional;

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
            return HttpResponseUtils.createUnauthorizedResponse("Session key is null");
        }

        if (!authorization.startsWith("Bearer ")) {
            return HttpResponseUtils.createUnauthorizedResponse("Session key is invalid");
        }

        String sessionKey = authorization.split(" ")[1];

        Optional<Session> raw_session = jdbi.withExtension(SessionDao.class, dao -> dao.find_by_session_key(sessionKey));

        if (raw_session.isPresent()) {
            Session session = raw_session.get();

            if (session.isValid()) {
                params.put("client_id", session.getClientId().toString());
                params.put("client_role", session.getRole());

                return null;
            }
            else {
                return HttpResponseUtils.createUnauthorizedResponse("Session key is expired");
            }
        }
        else {
            return HttpResponseUtils.createUnauthorizedResponse("Session key is invalid");
        }
    }
}
