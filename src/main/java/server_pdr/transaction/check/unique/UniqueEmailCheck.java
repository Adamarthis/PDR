package server_pdr.transaction.check.unique;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.ClientDao;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.ErrorResponseUtils;

import java.util.HashMap;

public class UniqueEmailCheck implements Executable {
    private final Jdbi jdbi;

    private final String emailField;

    public UniqueEmailCheck(String emailField, Jdbi jdbi) {
        this.emailField = emailField;

        this.jdbi = jdbi;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String email = params.get(emailField);

        if (jdbi.withExtension(ClientDao.class, dao -> dao.find_by_email(email)).isPresent()) {
            return ErrorResponseUtils.createBadRequestResponse("Email '" + email + "' is already exists", responseFactory);
        }

        return null;
    }
}
