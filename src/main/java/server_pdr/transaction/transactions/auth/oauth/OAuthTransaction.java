package server_pdr.transaction.transactions.auth.oauth;

import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.HttpResponseUtils;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

@Deprecated
public class OAuthTransaction extends AbstractTransaction {
    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String code = params.get("code");

        if (code != null) {
            code = URLDecoder.decode(code, StandardCharsets.UTF_8);
        }

        return HttpResponseUtils.createTextResponse(200, "OK", "{\"state\": \"" + params.get("state") + "\", \"code\": \"" + code + "\"}", ContentType.JSON, responseFactory);
    }
}
