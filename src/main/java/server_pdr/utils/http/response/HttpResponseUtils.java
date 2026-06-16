package server_pdr.utils.http.response;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.http.*;
import io.netty.util.CharsetUtil;

public class HttpResponseUtils {
    public static FullHttpResponse createResponse(int code, String message, String body, String content_type) {
        FullHttpResponse response = new DefaultFullHttpResponse(
                HttpVersion.HTTP_1_1,
                new HttpResponseStatus(code, message),
                Unpooled.copiedBuffer(body, CharsetUtil.UTF_8)
        );

        response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, content_type);

        return response;
    }

    public static FullHttpResponse createResponse(int code, String body, String contentType) {
        HttpResponseStatus status = HttpResponseStatus.valueOf(code);
        return createResponse(code, status.reasonPhrase(), body, contentType);
    }

    public static FullHttpResponse createJsonResponse(int code, String jsonBody) {
        return createResponse(code, jsonBody, "application/json");
    }
}
