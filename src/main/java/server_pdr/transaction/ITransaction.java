package server_pdr.transaction;

import io.netty.handler.codec.http.FullHttpResponse;

import java.util.HashMap;

public interface ITransaction extends Executable {
    FullHttpResponse check(HashMap<String, String> params);
}
