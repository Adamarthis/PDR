package server_pdr.transaction.transactions;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import org.jdbi.v3.core.Jdbi;
import server_pdr.Main;
import server_pdr.database.dao.AnswerDao;
import server_pdr.database.entity.Answer;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.IntegerValidator;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.http.ErrorResponseUtils;
import server_pdr.utils.http.HttpResponseUtils;
import server_pdr.transaction.check.JWTAccessCheck;
import server_pdr.utils.http.HttpUtils;
import server_pdr.utils.json.JsonUtils;

import java.util.HashMap;
import java.util.Optional;

public class GetAnswerTransaction extends AbstractTransaction {
    private final Jdbi jdbi;

    public GetAnswerTransaction(Jdbi jdbi) {
        this.jdbi = jdbi;

        super.addCheck(new IntegerValidator("aid"));
        super.addCheck(new JWTAccessCheck(Main.key));
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        int aid = Integer.parseInt(params.get("aid"));

        Optional<Answer> raw_answer = jdbi.withExtension(AnswerDao.class, dao->dao.find_by_id(aid));

        if (raw_answer.isPresent()) {
            Answer answer = raw_answer.get();

            return HttpResponseUtils.createTextResponse(200, "OK", JsonUtils.toJson(answer), ContentType.JSON);
        }
        else {
            return ErrorResponseUtils.createNotFoundResponse("Answer is not found");
        }
    }
}