package server_pdr.transaction.transactions.auth.oauth;

import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.builder.api.DefaultApi20;
import com.github.scribejava.core.oauth.OAuth20Service;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.statement.UnableToExecuteStatementException;
import server_pdr.database.dao.OAuthConfirmationDao;
import server_pdr.database.dto.UriDto;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.utils.generator.GeneratorUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.ErrorResponseUtils;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class GetOAuthUri extends AbstractTransaction {
    private final ServiceBuilder builder;
    private final DefaultApi20 api;
    private long expireDelay;

    private final Jdbi jdbi;

    public GetOAuthUri(ServiceBuilder builder, DefaultApi20 api, long expireDelay, Jdbi jdbi) {
        this.builder = builder;
        this.api = api;
        this.expireDelay = expireDelay;

        this.jdbi = jdbi;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String rawRedirectUri = params.get("redirect_uri");

        if (rawRedirectUri == null) {
            return ErrorResponseUtils.createBadRequestResponse("Missing path param 'redirect_uri'", responseFactory); //в запросе нет параметра redirect_uri
        }

        final String redirectUri = URLDecoder.decode(rawRedirectUri, StandardCharsets.UTF_8);

        String state = GeneratorUtils.generateUUID();

        OAuth20Service service = builder.callback(redirectUri).build(api); //Set callback uri

        String uri = service.getAuthorizationUrl(Map.of("state", state));

        //сохранить в БД
        try {
            jdbi.useExtension(OAuthConfirmationDao.class, dao->dao.insert(state, redirectUri, Instant.now().plusSeconds(expireDelay)));
        }
        catch (UnableToExecuteStatementException e) {
            return ErrorResponseUtils.createInternalServerError(e.getLocalizedMessage(), responseFactory);
        }

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(new UriDto(uri)), ContentType.JSON, responseFactory);
    }
}
