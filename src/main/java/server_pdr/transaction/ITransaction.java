package server_pdr.transaction;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;

import java.util.HashMap;

public interface ITransaction extends Executable {
    FullHttpResponse check(FullHttpRequest request, HashMap<String, String> params);
}
