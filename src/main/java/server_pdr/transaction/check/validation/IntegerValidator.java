package server_pdr.transaction.check.validation;

import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.ErrorResponseUtils;

import java.util.HashMap;

public class IntegerValidator implements Executable {
    private final String field;

    public IntegerValidator(String field) {
        this.field = field;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String value = params.get(field);

        try {
            Integer.parseInt(value);

            return null;
        }
        catch (NumberFormatException e) {
            return ErrorResponseUtils.createNotFoundResponse("Field's value of '" + field + "' is not an integer", responseFactory);
        }
    }
}