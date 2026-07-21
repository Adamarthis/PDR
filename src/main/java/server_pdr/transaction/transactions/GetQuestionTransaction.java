package server_pdr.transaction.transactions;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import org.jdbi.v3.core.Jdbi;
import server_pdr.Main;
import server_pdr.database.dao.QuestionDao;
import server_pdr.database.entity.Question;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.IntegerValidator;
import server_pdr.transaction.check.JWTAccessCheck;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.ErrorResponseUtils;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;
import java.util.Optional;

public class GetQuestionTransaction extends AbstractTransaction {
    private final Jdbi jdbi;

    public GetQuestionTransaction(Jdbi jdbi) {
        this.jdbi = jdbi;

        super.addCheck(new IntegerValidator("qid"));
        //super.addCheck(new SessionAccessCheck(jdbi));
        super.addCheck(new JWTAccessCheck(Main.key));
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        int qid = Integer.parseInt(params.get("qid"));

        Optional<Question> raw_question = jdbi.withExtension(QuestionDao.class, dao->dao.find_by_id(qid));

        if (raw_question.isPresent()) {
            Question question = raw_question.get();

            return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(question), ContentType.JSON);
        }
        else {
            return ErrorResponseUtils.createNotFoundResponse("Question is not found");
        }
    }
}