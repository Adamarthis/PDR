package server_pdr.transaction.check.validation;

import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.auth.ValidationUtils;
import server_pdr.utils.http.ErrorResponseUtils;

import java.util.HashMap;

public class NameValidator implements Executable {
    private final String nameField;

    public NameValidator(String nameField) {
        this.nameField = nameField;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String name = params.get(nameField);

        if (!ValidationUtils.nameIsValid(name)) {
            return ErrorResponseUtils.createBadRequestResponse("Name is invalid. Name pattern: " + ValidationUtils.NAME_PATTERN, responseFactory);
        }

        return null;
    }
}
