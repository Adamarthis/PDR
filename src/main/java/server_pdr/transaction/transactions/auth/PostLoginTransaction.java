package server_pdr.transaction.transactions.auth;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dto.SessionKeyDto;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.auth.AuthenticationCheck;
import server_pdr.transaction.check.RequiredBodyParamsCheck;
import server_pdr.utils.auth.SessionUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;

public class PostLoginTransaction extends AbstractTransaction {
    private final Jdbi jdbi;
    private final String idField, roleField;
    private final long expireDelay;

    public PostLoginTransaction(Jdbi jdbi, String idField, String roleField, long expireDelay) {
        this.jdbi = jdbi;
        this.idField = idField;
        this.roleField = roleField;
        this.expireDelay = expireDelay;

        super.addCheck(new RequiredBodyParamsCheck(new String[] {"name", "password"}));
        super.addCheck(new AuthenticationCheck("name", "password", idField, roleField, jdbi));
    }

    public PostLoginTransaction(Jdbi jdbi, long expireDelay) {
        this.jdbi = jdbi;
        this.idField = "client_id";
        this.roleField = "client_role";
        this.expireDelay = expireDelay;

        super.addCheck(new RequiredBodyParamsCheck(new String[] {"name", "password"}));
        super.addCheck(new AuthenticationCheck("name", "password", idField, roleField, jdbi));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String sessionKey = SessionUtils.generate(
                Long.parseLong(params.get(idField)),
                params.get(roleField),
                expireDelay,
                jdbi
        ); //Сессия на сутки

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(new SessionKeyDto(sessionKey)), ContentType.JSON, responseFactory);
    }
}
