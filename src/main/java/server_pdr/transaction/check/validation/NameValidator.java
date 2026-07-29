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

public class NameValidator implements Executable {
    private final Jdbi jdbi;

    private final String nameField;

    public NameValidator(String nameField, Jdbi jdbi) {
        this.nameField = nameField;

        this.jdbi = jdbi;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String name = params.get(nameField);

        if (!ValidationUtils.nameIsValid(name)) {
            return ErrorResponseUtils.createBadRequestResponse("Name is invalid. Name pattern: " + ValidationUtils.NAME_PATTERN, responseFactory);
        }
        if (jdbi.withExtension(ClientDao.class, dao -> dao.find_by_name(name)).isPresent()) {
            return ErrorResponseUtils.createBadRequestResponse("Name '" + name + "' is already exists", responseFactory);
        }

        return null;
    }
}
