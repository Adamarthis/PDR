package server_pdr.transaction.check;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.ClientDao;
import server_pdr.database.entity.Client;
import server_pdr.transaction.Executable;
import server_pdr.utils.auth.PasswordUtils;
import server_pdr.utils.http.NettyErrorResponseUtils;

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
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        String name = params.get(nameField);
        String password = params.get(passwordField);

        params.remove(passwordField); //надо затереть
        params.remove(nameField);

        if (name == null || password == null) {
            return NettyErrorResponseUtils.createBadRequestResponse("Missing name or password"); //Полей для авторизации нет
        }

        Optional<Client> raw_client = jdbi.withExtension(ClientDao.class, dao -> dao.find_by_name(name));

        if (raw_client.isEmpty()) {
            return NettyErrorResponseUtils.createUnauthorizedResponse("Invalid name or password"); //Клиент не найден
        }

        Client client = raw_client.get();

        if (!PasswordUtils.check(password, client.getPassword())) {
            return NettyErrorResponseUtils.createUnauthorizedResponse("Invalid name or password"); //Пароль не подходит
        }

        params.put("id", String.valueOf(client.getId())); //Передаю айди клиента дальше

        return null; //Успешно
    }
}
