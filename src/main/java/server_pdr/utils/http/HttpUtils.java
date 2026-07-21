package server_pdr.utils.http;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.http.*;
import io.netty.util.CharsetUtil;
import server_pdr.utils.file.FileUtils;

import java.io.IOException;

public class HttpUtils {
    public static final String PLAINTEXT = "text/plain";
    public static final String JSON = "application/json";
    public static final String HTML = "text/html";
    public static final String XML = "application/xml";
    public static final String FORM_URLENCODED = "application/x-www-form-urlencoded";
    public static final String MULTIPART_FORM_DATA = "multipart/form-data";
    public static final String CSS = "text/css";
    public static final String JAVASCRIPT = "application/javascript";
    public static final String PNG = "image/png";
    public static final String JPEG = "image/jpeg";
    public static final String GIF = "image/gif";
    public static final String SVG = "image/svg+xml";
    public static final String PDF = "application/pdf";

    public static FullHttpResponse createResponse(int code, String message, byte[] body, String content_type) {//надо добавить условие, что если тело пустое, то content-length не передаётся
        FullHttpResponse response = new DefaultFullHttpResponse(
                HttpVersion.HTTP_1_1,
                new HttpResponseStatus(code, message),
                Unpooled.wrappedBuffer(body)
        );

        response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, content_type);

        return response;
    }

    public static FullHttpResponse createNullResponse(int code, String message) {
        return createResponse(code, message, new byte[0], PLAINTEXT);
    }

    public static FullHttpResponse createFileResponse(String file_name, String content_type) throws IOException {
        return createResponse(200, "OK", FileUtils.getBytes(file_name), content_type);
    }

    public static FullHttpResponse createTextResponse(int code, String message, String body, String content_type) {
        return createResponse(code, message, body.getBytes(CharsetUtil.UTF_8), content_type);
    }

    public static FullHttpResponse createNotFoundResponse(String body) {
        return createTextResponse(404, "Not Found", "{\"message\": \"" + body + "\"}", HttpUtils.JSON);
    }

    public static FullHttpResponse createAccessDeniedResponse(String body) {
        return createTextResponse(403, "Access Denied", "{\"message\": \"" + body + "\"}", HttpUtils.JSON);
    }

    public static FullHttpResponse createUnauthorizedResponse(String body) {
        return createTextResponse(401, "Unauthorized", "{\"message\": \"" + body + "\"}", HttpUtils.JSON);
    }

    public static FullHttpResponse createBadRequestResponse(String body) {
        return createTextResponse(400, "Bad request", "{\"message\": \"" + body + "\"}", HttpUtils.JSON);
    }

    public static String getHeader(HttpMessage message, String header) {
        return message.headers().get(header);
    }

    public static String getHeader(HttpMessage message, CharSequence header) {
        return message.headers().get(header);
    }

    public static String getJSONBody(FullHttpRequest request) {
        String header = getHeader(request, "content-type");

        if (header == null || !header.toLowerCase().contains(JSON)) {
            return null;
        }

        ByteBuf content = request.content();
        return content.toString(CharsetUtil.UTF_8);
    }
}
