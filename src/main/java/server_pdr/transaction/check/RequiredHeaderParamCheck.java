package server_pdr.transaction.check;

import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.ErrorResponseUtils;

import java.util.HashMap;

public class RequiredHeaderParamCheck implements Executable {
    private final String headerName, paramName;

    public RequiredHeaderParamCheck(String headerName, String paramName) {
        this.headerName = headerName;
        this.paramName = paramName;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String headerValue = request.getHeader(headerName);

        if (headerValue == null) {
            return ErrorResponseUtils.createBadRequestResponse("Missing header: " + headerName, responseFactory); //Заголовка нет (missing header)
        }

        params.put(paramName, headerValue);

        return null;
    }
}
