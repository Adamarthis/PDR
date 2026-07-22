package server_pdr.transaction.transactions;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dto.SessionKeyDto;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.AuthenticationCheck;
import server_pdr.transaction.check.RequiredBodyParamsCheck;
import server_pdr.utils.auth.SessionUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;

public class PostLoginTransaction extends AbstractTransaction {
    private final Jdbi jdbi;
    private final long expireDelay;

    public PostLoginTransaction(Jdbi jdbi, long expireDelay) {
        this.jdbi = jdbi;
        this.expireDelay = expireDelay;

        super.addCheck(new RequiredBodyParamsCheck(new String[] {"name", "password"}));
        super.addCheck(new AuthenticationCheck("name", "password", jdbi));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String sessionKey = SessionUtils.generate(
                Long.parseLong(params.get("client_id")),
                params.get("client_role"),
                expireDelay,
                jdbi
        ); //Сессия на сутки

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(new SessionKeyDto(sessionKey)), ContentType.JSON, responseFactory);
    }
}
