package server_pdr.transaction;

import io.netty.handler.codec.http.FullHttpResponse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public abstract class AbstractTransaction implements ITransaction {
    protected List<Executable> checks;

    public AbstractTransaction() {
        checks = new ArrayList<>();
    }

    @Override
    public FullHttpResponse check(HashMap<String, String> params) {
        for (Executable check : this.checks) {
            FullHttpResponse response = check.execute(params);

            if (response != null) {
                return response;
            }
        }

        return null;
    }
}
