package server_pdr.transaction;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public abstract class AbstractTransaction implements ITransaction {
    private final List<Executable> checks;

    public AbstractTransaction() {
        checks = new ArrayList<>();
    }

    @Override
    public FullHttpResponse check(FullHttpRequest request, HashMap<String, String> params) {
        for (Executable check : this.checks) {
            FullHttpResponse response = check.execute(request, params);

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
