package server_pdr.transaction.transactions.resources.get;

import org.jdbi.v3.core.Jdbi;
import server_pdr.Main;
import server_pdr.database.dao.ThemeDao;
import server_pdr.database.entity.Theme;
import server_pdr.enums.Role;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.AccessLevelCheck;
import server_pdr.transaction.check.validation.IntegerValidator;
import server_pdr.transaction.check.auth.JwtAccessCheck;
import server_pdr.utils.http.*;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;
import java.util.Optional;

public class GetThemeTransaction extends AbstractTransaction {
    private final Jdbi jdbi;

    public GetThemeTransaction(Jdbi jdbi) {
        this.jdbi = jdbi;

        super.addCheck(new JwtAccessCheck("client_id", "client_role", Main.key));
        super.addCheck(new AccessLevelCheck("client_role", Role.CLIENT));
        super.addCheck(new IntegerValidator("tid"));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        int tid = Integer.parseInt(params.get("tid"));

        Optional<Theme> raw_theme = jdbi.withExtension(ThemeDao.class, dao->dao.find_by_id(tid));

        if (raw_theme.isPresent()) {
            Theme theme = raw_theme.get();

            return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(theme), ContentType.JSON, responseFactory);
        }
        else {
            return ErrorResponseUtils.createNotFoundResponse("Theme is not found", responseFactory);
        }
    }
}