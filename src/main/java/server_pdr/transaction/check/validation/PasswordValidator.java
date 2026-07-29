package server_pdr.transaction.check.validation;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.ClientDao;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.auth.ValidationUtils;
import server_pdr.utils.http.ErrorResponseUtils;

import java.util.HashMap;

public class PasswordValidator implements Executable {
    private final String passwordField;

    public PasswordValidator(String passwordField) {
        this.passwordField = passwordField;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String password = params.get(passwordField);

        if (!ValidationUtils.passwordIsValid(password)) {
            return ErrorResponseUtils.createBadRequestResponse("Password is invalid. Password pattern: " + ValidationUtils.PASSWORD_PATTERN, responseFactory);
        }

        return null;
    }
}
