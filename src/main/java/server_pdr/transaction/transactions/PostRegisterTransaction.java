package server_pdr.transaction.transactions;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.transaction.AbstractTransaction;
import server_pdr.transaction.check.RequiredBodyParamsCheck;

import java.util.HashMap;

public class PostRegisterTransaction extends AbstractTransaction {
    public PostRegisterTransaction() {
        super.addCheck(new RequiredBodyParamsCheck(new String[]{"name", "password"}));
    }

    @Override
    public FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params) {
        return null;
    }
}
