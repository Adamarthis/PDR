package server_pdr.transaction.transactions;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import org.jdbi.v3.core.Jdbi;
import server_pdr.Main;
import server_pdr.database.dao.ThemeDao;
import server_pdr.database.entity.Theme;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.IntegerValidator;
import server_pdr.transaction.check.JWTAccessCheck;
import server_pdr.utils.http.HttpUtils;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.ErrorResponseUtils;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;
import java.util.Optional;

public class GetThemeTransaction extends AbstractTransaction {
    private final Jdbi jdbi;

    public GetThemeTransaction(Jdbi jdbi) {
        this.jdbi = jdbi;

        super.addCheck(new IntegerValidator("tid"));
        super.addCheck(new JWTAccessCheck(Main.key));
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        int tid = Integer.parseInt(params.get("tid"));

        Optional<Theme> raw_theme = jdbi.withExtension(ThemeDao.class, dao->dao.find_by_id(tid));

        if (raw_theme.isPresent()) {
            Theme theme = raw_theme.get();

            return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(theme), ContentType.JSON);
        }
        else {
            return ErrorResponseUtils.createNotFoundResponse("Theme is not found");
        }
    }
}