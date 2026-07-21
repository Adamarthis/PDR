package server_pdr.transaction;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public abstract class AbstractTransaction implements ITransaction {
    private final List<Executable> checks;

    public AbstractTransaction() {
        checks = new ArrayList<>();
    }

    @Override
    public IHttpResponse check(IHttpRequest request, HashMap<String, String> params, IHttpResponseFactory responseFactory) throws Exception {
        for (Executable check : this.checks) {
            IHttpResponse response = check.execute(request, params, responseFactory);

            if (response != null) {
                return response;
            }
        }

        return null;
    }

    public void addCheck (Executable check) {
        this.checks.add(check);
    }
}
