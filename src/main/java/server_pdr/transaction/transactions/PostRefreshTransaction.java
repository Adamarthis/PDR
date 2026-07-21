package server_pdr.transaction.transactions;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dto.TokenDto;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.SessionAccessCheck;
import server_pdr.utils.auth.JWTUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import javax.crypto.SecretKey;
import java.util.HashMap;

public class PostRefreshTransaction extends AbstractTransaction {
    private final long expireDelay;
    private final SecretKey secretKey;

    public PostRefreshTransaction(Jdbi jdbi, long expireDelay, SecretKey secretKey) {
        this.expireDelay = expireDelay;
        this.secretKey = secretKey;

        super.addCheck(new SessionAccessCheck(jdbi));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String token = JWTUtils.generate(params.get("client_id"), params.get("client_role"), expireDelay, secretKey);

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(new TokenDto(token)), ContentType.JSON, responseFactory);
    }
}