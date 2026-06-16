package server_pdr.transaction.check;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.QuestionDao;
import server_pdr.database.entity.Question;
import server_pdr.transaction.Executable;

import java.util.HashMap;
import java.util.Optional;

public class QuestionExistsCheck implements Executable {
    private final Jdbi jdbi;

    public QuestionExistsCheck(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        if (!params.containsKey("qid")) {
            System.out.println("КЛЮЧА qid НЕ СУЩЕСТВУЕТ!");
            return null;
        }

        final int qid = Integer.parseInt(params.get("qid"));

        Optional<Question> question = jdbi.withExtension(QuestionDao.class, dao->dao.find_by_id(qid));

        if (question.isPresent()) {
            System.out.println("Вопрос "+qid+" существует: " + question);
        }
        else {
            System.out.println("Вопроса "+qid+" не существует");
        }

        return null;
    }
}
