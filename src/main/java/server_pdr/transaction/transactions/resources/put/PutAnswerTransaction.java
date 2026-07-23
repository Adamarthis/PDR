package server_pdr.transaction.transactions.resources.update;

import org.jdbi.v3.core.Jdbi;
import server_pdr.Main;
import server_pdr.enums.Role;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.AccessLevelCheck;
import server_pdr.transaction.check.IntegerValidator;
import server_pdr.transaction.check.JwtAccessCheck;
import server_pdr.transaction.check.RequiredBodyParamsCheck;

import java.util.HashMap;

public class UpdateAnswerTransaction extends AbstractTransaction {
    private final Jdbi jdbi;

    public UpdateAnswerTransaction(Jdbi jdbi) {
        this.jdbi = jdbi;

        super.addCheck(new JwtAccessCheck("client_id", "client_id", Main.key));
        super.addCheck(new AccessLevelCheck("client_id", Role.ADMIN));
        super.addCheck(new IntegerValidator("aid")); //from path
        super.addCheck(new RequiredBodyParamsCheck(new String[]{"qid", "text", "is_correct"}));
        super.addCheck(new IntegerValidator("qid"));
        super.addCheck(new IntegerValidator("is_correct"));
    }

    @Override
    public IHttpResponse execute(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        final int qid = Integer.parseInt(params.get("qid"));
        final String text = params.get("text");
        final boolean is_correct = Integer.parseInt(params.get("is_correct")) != 0;

        return null;
    }
}
