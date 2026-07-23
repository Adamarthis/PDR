package server_pdr.transaction.transactions.resources.post;

import org.jdbi.v3.core.Jdbi;
import server_pdr.Main;
import server_pdr.database.dao.AnswerDao;
import server_pdr.database.dao.QuestionDao;
import server_pdr.database.entity.Answer;
import server_pdr.database.entity.Question;
import server_pdr.enums.Role;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.AccessLevelCheck;
import server_pdr.transaction.check.IntegerValidator;
import server_pdr.transaction.check.JwtAccessCheck;
import server_pdr.transaction.check.RequiredBodyParamsCheck;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;

public class PostAnswerTransaction extends AbstractTransaction {
    private final Jdbi jdbi;

    public PostAnswerTransaction(Jdbi jdbi) {
        this.jdbi = jdbi;

        super.addCheck(new JwtAccessCheck("client_id", "client_id", Main.key));
        super.addCheck(new AccessLevelCheck("client_id", Role.ADMIN));
        super.addCheck(new RequiredBodyParamsCheck(new String[]{"aid", "text", "is_correct"}));
        super.addCheck(new IntegerValidator("aid"));
        super.addCheck(new IntegerValidator("is_correct"));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final int aid = Integer.parseInt(params.get("aid"));
        final String text = params.get("text");
        final boolean is_correct = Integer.parseInt(params.get("is_correct")) != 0;

        int id = jdbi.withExtension(AnswerDao.class, dao->dao.insert(aid, text, is_correct));

        Answer answer = new Answer(id, aid, text, is_correct);

        return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(answer), ContentType.JSON, responseFactory);
    }
}
