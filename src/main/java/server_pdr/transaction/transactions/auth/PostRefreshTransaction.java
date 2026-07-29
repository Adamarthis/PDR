package server_pdr.transaction.transactions.auth;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dto.TokenDto;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.auth.SessionAccessCheck;
import server_pdr.utils.auth.JwtUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import javax.crypto.SecretKey;
import java.util.HashMap;

public class PostRefreshTransaction extends AbstractTransaction {
    private final long expireDelay;
    private final String idField, roleField;
    private final SecretKey secretKey;

    public PostRefreshTransaction(Jdbi jdbi, String idField, String roleField, long expireDelay, SecretKey secretKey) {
        this.idField = idField;
        this.roleField = roleField;
        this.expireDelay = expireDelay;
        this.secretKey = secretKey;

        super.addCheck(new SessionAccessCheck(jdbi, idField, roleField));
    }

    public PostRefreshTransaction(Jdbi jdbi, long expireDelay, SecretKey secretKey) {
        this.idField = "client_id";
        this.roleField = "client_role";
        this.expireDelay = expireDelay;
        this.secretKey = secretKey;

        super.addCheck(new SessionAccessCheck(jdbi, idField, roleField));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String token = JwtUtils.generate(
                params.get(idField),
                params.get(roleField),
                expireDelay,
                secretKey
        );

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(new TokenDto(token)), ContentType.JSON, responseFactory);
    }
}