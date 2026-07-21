package server_pdr.transaction.transactions;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import org.jdbi.v3.core.Jdbi;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.utils.auth.SessionUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.ErrorResponseUtils;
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
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        String sessionKey = SessionUtils.generate(Long.parseLong(params.get("id")), params.get("role"), Long.parseLong(params.get("delayGetSessionKey")), jdbi);

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(sessionKey), ContentType.JSON);
    }
}