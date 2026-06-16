package server_pdr.transaction;

import io.netty.handler.codec.http.FullHttpResponse;

import java.util.HashMap;

public interface Executable {
    FullHttpResponse execute(HashMap<String, String> params);
}
