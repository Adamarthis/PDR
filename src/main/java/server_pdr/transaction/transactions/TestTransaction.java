package server_pdr.transaction.transactions;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import org.jdbi.v3.core.Jdbi;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.QuestionExistsCheck;

import java.util.HashMap;

public class TestTransaction extends AbstractTransaction {
    private final String val;

    public TestTransaction(Jdbi jdbi, String val) {
        this.val = val;

        super.checks.add(new QuestionExistsCheck(jdbi));
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        System.out.println(val + "\n" + params);

        return null;
    }
}
