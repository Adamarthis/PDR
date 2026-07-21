package server_pdr.transaction.transactions;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dto.TokenDto;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.SessionAccessCheck;
import server_pdr.utils.auth.JWTUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.NettyHttpResponseUtils;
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
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        String token = JWTUtils.generate(params.get("client_id"), params.get("client_role"), expireDelay, secretKey);

        return NettyHttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(new TokenDto(token)), ContentType.JSON);
    }
}