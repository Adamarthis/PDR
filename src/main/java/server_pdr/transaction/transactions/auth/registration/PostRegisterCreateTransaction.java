package server_pdr.transaction.transactions.auth.registration;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.EmailConfirmationDao;
import server_pdr.mail.builder.MessageBuilder;
import server_pdr.mail.transport.MailTransport;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.templator.Templator;
import server_pdr.templator.templates.ConfirmEmailTemplate;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.RequiredBodyParamsCheck;
import server_pdr.transaction.check.UniqueFileNameCheck;
import server_pdr.transaction.check.auth.registration.UniqueEmailConfigurationCheck;
import server_pdr.transaction.check.validation.EmailValidator;
import server_pdr.transaction.check.validation.NameValidator;
import server_pdr.transaction.check.validation.PasswordValidator;
import server_pdr.utils.auth.PasswordUtils;
import server_pdr.utils.generator.GeneratorUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.HttpResponseUtils;

import java.time.Instant;
import java.util.HashMap;

public class PostRegisterCreateTransaction extends AbstractTransaction {
    private final Templator templator;
    private final MailTransport transport;
    private final Jdbi jdbi;

    private final String mailName, mailFrom;
    private final String nameField, emailField, passwordField;
    private final long retryDelay, expireDelay;

    public PostRegisterCreateTransaction(String nameField, String emailField, String passwordField, long retryDelay, long expireDelay, Jdbi jdbi, MailTransport transport, String mailName, String mailFrom, Templator templator) {
        this.nameField = nameField;
        this.emailField = emailField;
        this.passwordField = passwordField;

        this.retryDelay = retryDelay;
        this.expireDelay = expireDelay;

        this.jdbi = jdbi;

        this.transport = transport;
        this.mailName = mailName;
        this.mailFrom = mailFrom;

        this.templator = templator;

        super.addCheck(new RequiredBodyParamsCheck(new String[]{nameField, emailField, passwordField}));
        super.addCheck(new UniqueEmailConfigurationCheck(emailField, jdbi)); //нет ли в БД уже записи по этой почте
        super.addCheck(new NameValidator(nameField, jdbi));
        super.addCheck(new EmailValidator(emailField, jdbi));
        super.addCheck(new PasswordValidator(passwordField));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final String name = params.get(nameField);
        final String email = params.get(emailField);
        final String password = params.get(passwordField);
        final String code = GeneratorUtils.generateConfirmCode();

        params.remove(passwordField);

        //Если Google закрыл соединение
        if (!transport.isConnected()) {
            transport.connect();
        }

        //Отправка письма с проверкой
        transport.send(new MessageBuilder(transport.getSession())
                        .setFrom(mailFrom, mailName)
                        .setRecipients(email)
                        .setSubject("Confirm email")
                        .setContent(templator.parse(new ConfirmEmailTemplate(
                                name,
                                "www.google.com/" + code,
                                Instant.now()
                        )), ContentType.HTML)
                        .build()
        );

        //Сохранение формы регистрации в БД
        jdbi.useExtension(EmailConfirmationDao.class, dao->dao.insert(
                email,
                name,
                PasswordUtils.hash(password, 12),
                code,
                Instant.now().plusSeconds(retryDelay),
                Instant.now().plusSeconds(expireDelay),
                3
        ));

        return HttpResponseUtils.createTextResponse(200, "OK", "Confirm your email", ContentType.PLAINTEXT, responseFactory);
    }
}