package server_pdr.transaction.check.auth.registration;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.EmailConfirmationDao;
import server_pdr.database.entity.EmailConfirmation;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.ErrorResponseUtils;

import java.util.HashMap;
import java.util.Optional;

@Deprecated
public class EmailConfigurationCheck implements Executable {
    private final Jdbi jdbi;
    private final String emailField;

    public EmailConfigurationCheck(String emailField, Jdbi jdbi) {
        this.emailField = emailField;

        this.jdbi = jdbi;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String email = params.get(emailField);

        Optional<EmailConfirmation> raw_confirmation = jdbi.withExtension(EmailConfirmationDao.class, dao->dao.find_by_email(email));

        if (raw_confirmation.isEmpty()) {
            return ErrorResponseUtils.createBadRequestResponse("No registration form with email: " + email, responseFactory); //Записи нет
        }

        EmailConfirmation confirmation = raw_confirmation.get();

        if (!confirmation.isNotExpired()) {
            jdbi.useExtension(EmailConfirmationDao.class, dao->dao.delete_by_email(email));
            return ErrorResponseUtils.createBadRequestResponse("Registration form is expired", responseFactory); //Запись есть, но она устарела
        }

        return null; //Запись есть, она валидна
    }
}
