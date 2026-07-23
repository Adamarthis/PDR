package server_pdr.utils.http;

import io.netty.util.CharsetUtil;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.utils.file.FileUtils;

public class HttpResponseUtils {
    public static IHttpResponse createTextResponse(int code, String message, String body, String contentType, IHttpResponseFactory responseFactory) throws Exception {
        return responseFactory.create().setCode(code).setMessage(message).setBody(body.getBytes(CharsetUtil.UTF_8)).setContentType(contentType);
    }

    public static IHttpResponse createFileResponse(String fileName, String contentType, IHttpResponseFactory responseFactory) throws Exception {
        return responseFactory.create().setCode(200).setMessage("OK").setBody(FileUtils.getBytes(fileName)).setContentType(contentType);
    }

    public static IHttpResponse createEmptyResponse(IHttpResponseFactory responseFactory) throws Exception {
        return responseFactory.create().setCode(200).setMessage("OK").setBody(new byte[0]);
    }
}