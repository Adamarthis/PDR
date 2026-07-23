package server_pdr.utils.http;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.http.*;
import io.netty.util.CharsetUtil;
import server_pdr.utils.file.FileUtils;

import java.io.IOException;

@Deprecated
public class NettyHttpResponseUtils {
    public static FullHttpResponse createResponse(int code, String message, byte[] body, String contentType) {
        FullHttpResponse response = new DefaultFullHttpResponse(
                HttpVersion.HTTP_1_1,
                new HttpResponseStatus(code, message),
                Unpooled.wrappedBuffer(body)
        );

        response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());

        if (body.length != 0) {
            response.headers().set(HttpHeaderNames.CONTENT_TYPE, contentType);
        }

        return response;
    }

    public static FullHttpResponse createTextResponse(int code, String message, String body, String contentType) {
        return createResponse(code, message, body.getBytes(CharsetUtil.UTF_8), contentType);
    }

    public static FullHttpResponse createFileResponse(String fileName, String contentType) throws IOException {
        return createResponse(200, "OK", FileUtils.getBytes(fileName), contentType);
    }
}