package server_pdr.transaction.transactions.resources.post;

import org.jdbi.v3.core.Jdbi;
import server_pdr.Main;
import server_pdr.database.dao.QuestionDao;
import server_pdr.database.entity.Question;
import server_pdr.enums.Role;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.AccessLevelCheck;
import server_pdr.transaction.check.validation.IntegerValidator;
import server_pdr.transaction.check.auth.JwtAccessCheck;
import server_pdr.transaction.check.RequiredBodyParamsCheck;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;

public class PostQuestionTransaction extends AbstractTransaction {
    private final Jdbi jdbi;

    public PostQuestionTransaction(Jdbi jdbi) {
        this.jdbi = jdbi;

        super.addCheck(new JwtAccessCheck("client_id", "client_id", Main.key));
        super.addCheck(new AccessLevelCheck("client_id", Role.ADMIN));
        super.addCheck(new RequiredBodyParamsCheck(new String[]{"tid", "description", "image_path"}));
        super.addCheck(new IntegerValidator("tid"));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final int tid = Integer.parseInt(params.get("tid"));
        final String description = params.get("description");
        final String image_path = params.get("image_path");

        int id = jdbi.withExtension(QuestionDao.class, dao->dao.insert(tid, description, image_path));

        Question question = new Question(id, tid, description, image_path);

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(question), ContentType.JSON, responseFactory);
    }
}
