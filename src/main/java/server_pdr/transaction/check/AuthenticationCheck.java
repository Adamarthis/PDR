package server_pdr.transaction.check;

import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.ClientDao;
import server_pdr.database.entity.Client;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.Executable;
import server_pdr.utils.auth.PasswordUtils;
import server_pdr.utils.http.ErrorResponseUtils;

import java.util.HashMap;
import java.util.Optional;

public class AuthenticationCheck implements Executable {
    private final String nameField, passwordField;
    private final Jdbi jdbi;

    public AuthenticationCheck(Jdbi jdbi) {
        this.jdbi = jdbi;
        this.nameField = "name";
        this.passwordField = "password";
    }

    public AuthenticationCheck(String nameField, String passwordField, Jdbi jdbi) {
        this.nameField = nameField;
        this.passwordField = passwordField;
        this.jdbi = jdbi;
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        String name = params.get(nameField);
        String password = params.get(passwordField);

        params.remove(passwordField); //надо затереть
        params.remove(nameField);

        if (name == null || password == null) {
            return ErrorResponseUtils.createBadRequestResponse("Missing name or password", responseFactory); //Полей для авторизации нет
        }

        Optional<Client> raw_client = jdbi.withExtension(ClientDao.class, dao -> dao.find_by_name(name));

        if (raw_client.isEmpty()) {
            return ErrorResponseUtils.createUnauthorizedResponse("Invalid name or password", responseFactory); //Клиент не найден
        }

        Client client = raw_client.get();

        if (!PasswordUtils.check(password, client.getPassword())) {
            return ErrorResponseUtils.createUnauthorizedResponse("Invalid name or password", responseFactory); //Пароль не подходит
        }

        params.put("client_id", String.valueOf(client.getId())); //Передаю айди клиента дальше
        params.put("client_role", String.valueOf(client.getRole()));

        return null; //Успешно
    }
}
