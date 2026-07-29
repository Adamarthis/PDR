package server_pdr.transaction.transactions.auth.registration;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.ClientDao;
import server_pdr.database.dao.EmailConfirmationDao;
import server_pdr.database.dto.SessionKeyDto;
import server_pdr.database.entity.EmailConfirmation;
import server_pdr.enums.Role;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.RequiredBodyParamsCheck;
import server_pdr.utils.auth.PasswordUtils;
import server_pdr.utils.auth.SessionUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.ErrorResponseUtils;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;
import java.util.Optional;

public class PostRegisterConfirmTransaction extends AbstractTransaction {
    private final Jdbi jdbi;

    private final String emailField, codeField;
    private final String role;
    private final long expireDelay;

    public PostRegisterConfirmTransaction(String emailField, String codeField, Role role, long expireDelay, Jdbi jdbi) {
        this.emailField = emailField;
        this.codeField = codeField;
        this.role = role.getName();
        this.expireDelay = expireDelay;

        this.jdbi = jdbi;

        super.addCheck(new RequiredBodyParamsCheck(new String[]{emailField, codeField}));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String email = params.get(emailField);
        final String code = params.get(codeField);

        Optional<EmailConfirmation> raw_confirmation = jdbi.withExtension(EmailConfirmationDao.class, dao->dao.find_by_email(email));

        if (raw_confirmation.isEmpty()) {
            return ErrorResponseUtils.createBadRequestResponse("No registration form with email: " + email, responseFactory); //Записи нет
        }

        EmailConfirmation confirmation = raw_confirmation.get();

        if (!confirmation.isNotExpired()) {
            jdbi.useExtension(EmailConfirmationDao.class, dao->dao.delete_by_email(email));
            return ErrorResponseUtils.createBadRequestResponse("Registration form is expired", responseFactory); //Запись есть, но она устарела
        }

        if (confirmation.getCode().equals(code)) {//code is correct
            final String name = confirmation.getName(), password = confirmation.getPassword();

            long id = jdbi.withExtension(ClientDao.class, dao -> dao.insert(name, email, PasswordUtils.hash(password, 12), role));

            String sessionKey = SessionUtils.generate(id, role, expireDelay, jdbi);

            //remove
            jdbi.useExtension(EmailConfirmationDao.class, dao->dao.delete_by_email(email));

            return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(new SessionKeyDto(sessionKey)), ContentType.JSON, responseFactory);
        }
        else { //code is incorrect (ТУТ ВОЗМОЖНО ОШИБКА ВЫВОДА КОЛ-ВА ПОПЫТОК ТАК-КАК Я СДЕЛАЛ ТЕСТ, И У МЕНЯ БЫЛО ВИЗУАЛЬНО 4 ПОПЫТКИ, ХОТЯ ПО ДЕФОЛТУ ИХЗ ТРИ)
            int attempts = confirmation.getAttempts();

            if (attempts > 1) {//decrease
                jdbi.useExtension(EmailConfirmationDao.class, dao -> dao.decrease_attempts(email));
            }
            else { //0 attempts remaining, delete
                jdbi.useExtension(EmailConfirmationDao.class, dao->dao.delete_by_email(email));
            }

            return ErrorResponseUtils.createBadRequestResponse("Incorrect code. " + (attempts - 1) + " attempts remaining", responseFactory);
        }
    }
}