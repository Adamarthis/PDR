package server_pdr.transaction.transactions.auth;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.statement.UnableToExecuteStatementException;
import server_pdr.database.dao.ClientDao;
import server_pdr.database.dto.SessionKeyDto;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.RequiredBodyParamsCheck;
import server_pdr.transaction.check.unique.UniqueEmailCheck;
import server_pdr.transaction.check.unique.UniqueNameCheck;
import server_pdr.transaction.check.validation.EmailValidator;
import server_pdr.transaction.check.validation.NameValidator;
import server_pdr.transaction.check.validation.PasswordValidator;
import server_pdr.transaction.check.validation.RoleValidator;
import server_pdr.utils.auth.PasswordUtils;
import server_pdr.utils.auth.SessionUtils;
import server_pdr.utils.http.*;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;

@Deprecated
public class PostAdminRegisterTransaction extends AbstractTransaction {
    private final long expireDelay;
    private final String nameField, emailField, passwordField, roleField;
    private final Jdbi jdbi;

    public PostAdminRegisterTransaction(long expireDelay, String nameField, String emailField, String passwordField, String roleField, Jdbi jdbi) {
        this.expireDelay = expireDelay;
        this.nameField = nameField;
        this.emailField = emailField;
        this.passwordField = passwordField;
        this.roleField = roleField;
        this.jdbi = jdbi;

        super.addCheck(new RequiredBodyParamsCheck(new String[]{nameField, emailField, passwordField, roleField}));

        super.addCheck(new RoleValidator(roleField));

        super.addCheck(new NameValidator(nameField));
        super.addCheck(new UniqueNameCheck(nameField, jdbi));

        super.addCheck(new EmailValidator(emailField));
        super.addCheck(new UniqueEmailCheck(emailField, jdbi));

        super.addCheck(new PasswordValidator(passwordField));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String name = params.get(nameField);
        final String email = params.get(emailField);
        final String password = params.get(passwordField);
        final String role = params.get(roleField);

        params.remove(nameField); //надо затереть
        params.remove(emailField);
        params.remove(passwordField);
        params.remove(roleField);

        try {
            long id = jdbi.withExtension(ClientDao.class, dao -> dao.insert(name, email, PasswordUtils.hash(password, 12), role));

            String sessionKey = SessionUtils.generate(id, role, expireDelay, jdbi);

            return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(new SessionKeyDto(sessionKey)), ContentType.JSON, responseFactory);
        }
        catch (UnableToExecuteStatementException e) {
            return ErrorResponseUtils.createInternalServerError(e.getLocalizedMessage(), responseFactory);
        }
    }
}
