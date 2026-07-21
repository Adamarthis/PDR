package server_pdr.server.connector;

public interface IHttpRequest {
    String getHeader(String name);
    byte[] getBody();
}