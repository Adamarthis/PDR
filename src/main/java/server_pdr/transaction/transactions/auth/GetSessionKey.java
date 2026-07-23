package server_pdr.transaction.transactions.auth;

import org.jdbi.v3.core.Jdbi;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.utils.auth.SessionUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;

@Deprecated
public class GetSessionKey extends AbstractTransaction {
    private final Jdbi jdbi;

    public GetSessionKey(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String sessionKey = SessionUtils.generate(Long.parseLong(params.get("id")), params.get("role"), Long.parseLong(params.get("delayGetSessionKey")), jdbi);

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(sessionKey), ContentType.JSON, responseFactory);
    }
}