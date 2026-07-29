package server_pdr.utils.http;

import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.database.dto.ExceptionMessageDto;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.utils.json.JsonUtils;

public class ErrorResponseUtils {

    public static IHttpResponse createNotFoundResponse(String message, IHttpResponseFactory responseFactory) throws Exception {
        return createErrorResponse(404, "Not Found", message, responseFactory);
    }

    public static IHttpResponse createAccessDeniedResponse(String message, IHttpResponseFactory responseFactory) throws Exception {
        return createErrorResponse(403, "Access Denied", message, responseFactory);
    }

    public static IHttpResponse createUnauthorizedResponse(String message, IHttpResponseFactory responseFactory) throws Exception {
        return createErrorResponse(401, "Unauthorized", message, responseFactory);
    }

    public static IHttpResponse createBadRequestResponse(String message, IHttpResponseFactory responseFactory) throws Exception {
        return createErrorResponse(400, "Bad request", message, responseFactory);
    }

    public static IHttpResponse createTooManyRequestsResponse(String message, IHttpResponseFactory responseFactory) throws Exception {
        return createErrorResponse(429, "Too Many Requests", message, responseFactory);
    }

    public static IHttpResponse createInternalServerError(String message, IHttpResponseFactory responseFactory) throws Exception {
        return createErrorResponse(500, "Internal server error", message, responseFactory);
    }

    private static IHttpResponse createErrorResponse(int code, String statusText, String message, IHttpResponseFactory responseFactory) throws Exception {
        String json = JsonUtils.toJson(new ExceptionMessageDto(message));
        return HttpResponseUtils.createTextResponse(code, statusText, json, ContentType.JSON, responseFactory);
    }
}