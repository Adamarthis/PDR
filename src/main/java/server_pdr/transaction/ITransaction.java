package server_pdr.transaction;

import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;

import java.util.HashMap;

public interface ITransaction extends Executable {
    IHttpResponse check(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception;
}
