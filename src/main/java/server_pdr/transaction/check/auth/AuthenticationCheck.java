package server_pdr.transaction.check.auth;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.ClientDao;
import server_pdr.database.entity.Client;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.transaction.transactions.auth.login.LoginWith;
import server_pdr.utils.auth.PasswordUtils;
import server_pdr.utils.http.ErrorResponseUtils;

import java.util.HashMap;
import java.util.Optional;

public class AuthenticationCheck implements Executable {
    private final String identificationField, passwordField;
    private final String idField, roleField;
    private final Jdbi jdbi;

    private final LoginWith loginWith;

    public AuthenticationCheck(String identificationField, String passwordField, String idField, String roleField, Jdbi jdbi, LoginWith loginWith) {
        this.identificationField = identificationField;
        this.passwordField = passwordField;
        this.idField = idField;
        this.roleField = roleField;
        this.jdbi = jdbi;

        this.loginWith = loginWith;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String identification = params.get(identificationField);
        String password = params.get(passwordField);

        params.remove(passwordField); //надо затереть
        params.remove(identificationField);

        if (identification == null || password == null) {
            return ErrorResponseUtils.createBadRequestResponse("Missing " + loginWith.getName() + " or password", responseFactory); //Полей для авторизации нет
        }

        Optional<Client> raw_client;

        switch (loginWith) {
            case NAME -> raw_client = jdbi.withExtension(ClientDao.class, dao -> dao.find_by_name(identification));
            case EMAIL -> raw_client = jdbi.withExtension(ClientDao.class, dao -> dao.find_by_email(identification));
            default -> {
                return ErrorResponseUtils.createInternalServerError("Unknown login with type: " + loginWith + " (name: " + loginWith.getName() + ")", responseFactory);
            }
        }

        if (raw_client.isEmpty()) {
            return ErrorResponseUtils.createUnauthorizedResponse("Invalid " + loginWith.getName() + " or password", responseFactory); //Клиент не найден
        }

        Client client = raw_client.get();

        if (client.getPassword().isEmpty() || !PasswordUtils.check(password, client.getPassword())) {
            return ErrorResponseUtils.createUnauthorizedResponse("Invalid " + loginWith.getName() + " or password", responseFactory); //Пароль не подходит
        }

        params.put(idField, String.valueOf(client.getId())); //Передаю айди клиента дальше
        params.put(roleField, String.valueOf(client.getRole()));

        return null; //Успешно
    }
}
