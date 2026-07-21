package server_pdr.server.connector;

public interface IHttpResponse {
    IHttpResponse setCode(int code);
    IHttpResponse setMessage(String message);
    IHttpResponse setContentType(String contentType);
    IHttpResponse setBody(byte[] body);
}