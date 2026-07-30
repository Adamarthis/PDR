package server_pdr.transaction.transactions.auth.registration;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.statement.UnableToExecuteStatementException;
import server_pdr.database.dao.EmailConfirmationDao;
import server_pdr.database.dto.EmailConfirmationDto;
import server_pdr.mail.builder.MessageBuilder;
import server_pdr.mail.transport.MailTransport;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.templator.Templator;
import server_pdr.templator.templates.ConfirmEmailTemplate;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.RequiredBodyParamsCheck;
import server_pdr.transaction.check.auth.registration.UniqueEmailConfigurationCheck;
import server_pdr.transaction.check.unique.UniqueEmailCheck;
import server_pdr.transaction.check.unique.UniqueNameCheck;
import server_pdr.transaction.check.validation.EmailValidator;
import server_pdr.transaction.check.validation.NameValidator;
import server_pdr.transaction.check.validation.PasswordValidator;
import server_pdr.utils.auth.PasswordUtils;
import server_pdr.utils.generator.GeneratorUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.ErrorResponseUtils;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import java.time.Instant;
import java.util.HashMap;

public class PostRegisterCreateTransaction extends AbstractTransaction {
    private final Templator templator;
    private final MailTransport transport;
    private final Jdbi jdbi;

    private final String mailName, mailFrom;
    private final String nameField, emailField, passwordField;
    private final long retryDelay, expireDelay;
    private final int attempts;

    public PostRegisterCreateTransaction(String nameField, String emailField, String passwordField, long retryDelay, long expireDelay, int attempts, Jdbi jdbi, MailTransport transport, String mailName, String mailFrom, Templator templator) {
        this.nameField = nameField;
        this.emailField = emailField;
        this.passwordField = passwordField;

        this.retryDelay = retryDelay;
        this.expireDelay = expireDelay;
        this.attempts = attempts;

        this.jdbi = jdbi;

        this.transport = transport;
        this.mailName = mailName;
        this.mailFrom = mailFrom;

        this.templator = templator;

        super.addCheck(new RequiredBodyParamsCheck(new String[]{nameField, emailField, passwordField}));

        super.addCheck(new NameValidator(nameField));
        super.addCheck(new UniqueNameCheck(nameField, jdbi));

        super.addCheck(new EmailValidator(emailField));
        super.addCheck(new UniqueEmailCheck(emailField, jdbi));

        super.addCheck(new PasswordValidator(passwordField));

        super.addCheck(new UniqueEmailConfigurationCheck(emailField, jdbi)); //нет ли в БД уже записи по этой почте
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String name = params.get(nameField);
        final String email = params.get(emailField);
        final String password = params.get(passwordField);
        final String code = GeneratorUtils.generateConfirmCode();

        params.remove(passwordField);

        try {
            //Сохранение формы регистрации в БД
            jdbi.useExtension(EmailConfirmationDao.class, dao->dao.insert(
                    email,
                    name,
                    PasswordUtils.hash(password, 12),
                    code,
                    Instant.now().plusSeconds(retryDelay),
                    Instant.now().plusSeconds(expireDelay),
                    attempts
            ));
        }
        catch (UnableToExecuteStatementException e) {
            return ErrorResponseUtils.createInternalServerError(e.getLocalizedMessage(), responseFactory);
        }

        //Если Google закрыл соединение
        if (!transport.isConnected()) {
            transport.connect();
        }

        //Отправка письма с проверкой
        transport.send(new MessageBuilder(transport.getSession())
                        .setFrom(mailFrom, mailName)
                        .setRecipients(email)
                        .setSubject("Email verification")
                        .setContent(templator.parse(new ConfirmEmailTemplate(name, code, (int) (expireDelay / 60))), ContentType.HTML)
                        .build()
        );

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(new EmailConfirmationDto(name, email, retryDelay, expireDelay, attempts)), ContentType.JSON, responseFactory);
    }
}