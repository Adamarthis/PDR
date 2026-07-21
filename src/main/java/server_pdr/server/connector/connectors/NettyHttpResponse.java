package server_pdr.server.connector.connectors;

import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.utils.http.NettyHttpResponseUtils;

public class NettyHttpResponse implements IHttpResponse {
    private int code;
    private String message, contentType;
    private byte[] body;

    public NettyHttpResponse() {
        this.message = "";
        this.contentType = "";
        this.body = new byte[0];
    }

    @Override
    public IHttpResponse setCode(int code) {
        this.code = code;

        return this;
    }

    @Override
    public IHttpResponse setMessage(String message) {
        this.message = message;

        return this;
    }

    @Override
    public IHttpResponse setContentType(String contentType) {
        this.contentType = contentType;

        return this;
    }

    @Override
    public IHttpResponse setBody(byte[] body) {
        this.body = body;

        return this;
    }

    public FullHttpResponse build() {
        return NettyHttpResponseUtils.createResponse(code, message, body, contentType);
    }
}
