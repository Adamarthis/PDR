package server_pdr.utils.http;

import io.netty.util.CharsetUtil;
import server_pdr.server.connector.IHttpRequest;

public class HttpUtils {
    public static String getJson(IHttpRequest request) {
        String header = request.getHeader("content-type");

        if (header == null || !header.toLowerCase().contains(ContentType.JSON)) {
            return null;
        }

        return new String(request.getBody(), CharsetUtil.UTF_8);
    }
}