package server_pdr.transaction.transactions.resources.get;

import org.jdbi.v3.core.Jdbi;
import server_pdr.Main;
import server_pdr.database.dao.AnswerDao;
import server_pdr.database.entity.Answer;
import server_pdr.enums.Role;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.AccessLevelCheck;
import server_pdr.transaction.check.validation.IntegerValidator;
import server_pdr.utils.http.*;
import server_pdr.transaction.check.auth.JwtAccessCheck;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;
import java.util.Optional;

public class GetAnswerTransaction extends AbstractTransaction {
    private final Jdbi jdbi;

    public GetAnswerTransaction(Jdbi jdbi) {
        this.jdbi = jdbi;

        super.addCheck(new JwtAccessCheck("client_id", "client_role", Main.key));
        super.addCheck(new AccessLevelCheck("client_role", Role.CLIENT));
        super.addCheck(new IntegerValidator("aid"));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        int aid = Integer.parseInt(params.get("aid"));

        Optional<Answer> raw_answer = jdbi.withExtension(AnswerDao.class, dao->dao.find_by_id(aid));

        if (raw_answer.isPresent()) {
            Answer answer = raw_answer.get();

            return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(answer), ContentType.JSON, responseFactory);
        }
        else {
            return ErrorResponseUtils.createNotFoundResponse("Answer is not found", responseFactory);
        }
    }
}