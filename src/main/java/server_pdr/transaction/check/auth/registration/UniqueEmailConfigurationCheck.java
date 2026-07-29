package server_pdr.transaction.check.auth.registration;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.EmailConfirmationDao;
import server_pdr.database.entity.EmailConfirmation;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.http.ErrorResponseUtils;
import server_pdr.utils.time.TimeUtils;

import java.time.Instant;
import java.util.HashMap;
import java.util.Optional;

public class UniqueEmailConfigurationCheck implements Executable {
    private final Jdbi jdbi;
    private final String emailField;

    public UniqueEmailConfigurationCheck(String emailField, Jdbi jdbi) {
        this.emailField = emailField;

        this.jdbi = jdbi;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String email = params.get(emailField);

        Optional<EmailConfirmation> raw_confirmation = jdbi.withExtension(EmailConfirmationDao.class, dao->dao.find_by_email(email));

        if (raw_confirmation.isPresent()) {
            EmailConfirmation confirmation = raw_confirmation.get();

            if (confirmation.isRetryable()) {
                jdbi.useExtension(EmailConfirmationDao.class, dao->dao.delete_by_email(email));
            }
            else {
                long seconds = TimeUtils.getWaitTimeFormatted(Instant.now(), confirmation.getRetryAt());

                return ErrorResponseUtils.createTooManyRequestsResponse("Too many requests. Retry it in " + seconds + " seconds", responseFactory); //Запись есть, но она слишком новая
            }
        }

        return null; //Записи либо нет, либо её можно перезаписать
    }
}
