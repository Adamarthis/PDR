package server_pdr.transaction;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;

import java.util.HashMap;

public interface Executable {
    FullHttpResponse execute(FullHttpRequest request, HashMap<String, String> params);
}
