package server_pdr.utils.http;

import io.netty.handler.codec.http.FullHttpResponse;

@Deprecated
public class NettyErrorResponseUtils {

    public static FullHttpResponse createNotFoundResponse(String message) {
        return createErrorResponse(404, "Not Found", message);
    }

    public static FullHttpResponse createAccessDeniedResponse(String message) {
        return createErrorResponse(403, "Access Denied", message);
    }

    public static FullHttpResponse createUnauthorizedResponse(String message) {
        return createErrorResponse(401, "Unauthorized", message);
    }

    public static FullHttpResponse createBadRequestResponse(String message) {
        return createErrorResponse(400, "Bad request", message);
    }

    private static FullHttpResponse createErrorResponse(int code, String statusText, String message) {
        String body = "{\"message\": \"" + message + "\"}";
        return NettyHttpResponseUtils.createTextResponse(code, statusText, body, ContentType.JSON);
    }
}