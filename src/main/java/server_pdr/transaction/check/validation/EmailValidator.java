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

public class EmailValidator implements Executable {
    private final Jdbi jdbi;

    private final String emailField;

    public EmailValidator(String emailField, Jdbi jdbi) {
        this.emailField = emailField;

        this.jdbi = jdbi;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String email = params.get(emailField);

        if (!ValidationUtils.emailIsValid(email)) {
            return ErrorResponseUtils.createBadRequestResponse("Email is invalid. Email pattern: " + ValidationUtils.EMAIL_PATTERN, responseFactory);
        }
        if (jdbi.withExtension(ClientDao.class, dao -> dao.find_by_email(email)).isPresent()) {
            return ErrorResponseUtils.createBadRequestResponse("Email '" + email + "' is already exists", responseFactory);
        }

        return null;
    }
}
