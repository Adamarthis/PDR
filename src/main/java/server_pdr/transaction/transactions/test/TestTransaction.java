package server_pdr.transaction.transactions.test;

import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.HttpResponseUtils;

import java.util.HashMap;

@Deprecated
public class TestTransaction extends AbstractTransaction {
    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        System.out.println("Name param: " + params.get("name"));
        System.out.println("ID param: " + params.get("client_id"));

        return HttpResponseUtils.createTextResponse(200, "OK", "Hello world!", ContentType.PLAINTEXT, responseFactory);
    }
}
