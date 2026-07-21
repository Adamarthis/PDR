package server_pdr.transaction.transactions;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.ClientDao;
import server_pdr.database.dto.SessionKeyDto;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.RequiredBodyParamsCheck;
import server_pdr.utils.auth.PasswordUtils;
import server_pdr.utils.auth.SessionUtils;
import server_pdr.utils.auth.ValidationUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.ErrorResponseUtils;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.http.HttpUtils;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;

@Deprecated
public class PostRegisterTransaction extends AbstractTransaction {
    private final long expireDelay;
    private final String nameField, passwordField, roleField;
    private final Jdbi jdbi;

    public PostRegisterTransaction(long expireDelay, String nameField, String passwordField, String roleField, Jdbi jdbi) {
        this.expireDelay = expireDelay;
        this.nameField = nameField;
        this.passwordField = passwordField;
        this.roleField = roleField;
        this.jdbi = jdbi;

        super.addCheck(new RequiredBodyParamsCheck(new String[]{"name", "password", "role"}));
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        final String name = params.get(nameField);
        final String password = params.get(passwordField);
        final String role = params.get(roleField);

        params.remove(nameField); //надо затереть
        params.remove(passwordField);
        params.remove(roleField);

        //check (можно вынести в проверку)
        if (!ValidationUtils.nameIsValid(name)) {
            return ErrorResponseUtils.createBadRequestResponse("Name is invalid. Name pattern: " + ValidationUtils.NAME_PATTERN);
        }
        if (jdbi.withExtension(ClientDao.class, dao -> dao.find_by_name(name)).isPresent()) {
            return ErrorResponseUtils.createBadRequestResponse("Name '" + name + "' is already exists");
        }
        if (!ValidationUtils.passwordIsValid(password)) {
            return ErrorResponseUtils.createBadRequestResponse("Password is invalid. Password pattern: " + ValidationUtils.PASSWORD_PATTERN);
        }
        if (!ValidationUtils.roleIsValid(role)) {
            return ErrorResponseUtils.createBadRequestResponse("Role is invalid");
        }

        long id = jdbi.withExtension(ClientDao.class, dao -> dao.insert(name, PasswordUtils.hash(password, 12), role));

        String sessionKey = SessionUtils.generate(id, role, expireDelay, jdbi);

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(new SessionKeyDto(sessionKey)), ContentType.JSON);
    }
}
