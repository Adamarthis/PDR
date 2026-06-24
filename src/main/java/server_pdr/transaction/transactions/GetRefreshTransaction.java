package server_pdr.transaction.transactions;

import io.jsonwebtoken.Jwts;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.AnswerDao;
import server_pdr.database.dto.TokenDto;
import server_pdr.database.entity.Answer;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.IntegerValidator;
import server_pdr.transaction.check.SessionAccessCheck;
import server_pdr.utils.http.response.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Optional;

public class GetRefreshTransaction extends AbstractTransaction {
    private final long expireDelay;
    private final SecretKey secretKey;

    public GetRefreshTransaction(Jdbi jdbi, long expireDelay, SecretKey secretKey) {
        this.expireDelay = expireDelay;
        this.secretKey = secretKey;

        super.addCheck(new SessionAccessCheck(jdbi));
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        String token = Jwts.builder()
                .subject(params.get("client_id"))
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusSeconds(expireDelay)))
                .claim("role", params.get("client_role"))
                .signWith(secretKey)
                .compact();

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(new TokenDto(token)), HttpResponseUtils.JSON);
    }
}