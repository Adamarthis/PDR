package server_pdr.transaction.transactions.resources.get;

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
import server_pdr.utils.http.*;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;
import java.util.Optional;

public class GetQuestionTransaction extends AbstractTransaction {
    private final Jdbi jdbi;

    public GetQuestionTransaction(Jdbi jdbi) {
        this.jdbi = jdbi;

        super.addCheck(new JwtAccessCheck("client_id", "client_role", Main.key));
        super.addCheck(new AccessLevelCheck("client_role", Role.CLIENT));
        super.addCheck(new IntegerValidator("qid"));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        int qid = Integer.parseInt(params.get("qid"));

        Optional<Question> raw_question = jdbi.withExtension(QuestionDao.class, dao->dao.find_by_id(qid));

        if (raw_question.isPresent()) {
            Question question = raw_question.get();

            return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(question), ContentType.JSON, responseFactory);
        }
        else {
            return ErrorResponseUtils.createNotFoundResponse("Question is not found", responseFactory);
        }
    }
}