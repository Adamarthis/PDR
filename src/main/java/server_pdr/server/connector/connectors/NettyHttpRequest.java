package server_pdr.server.connector.connectors;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.http.FullHttpRequest;
import server_pdr.server.connector.IHttpRequest;

public class NettyHttpRequest implements IHttpRequest {
    private final FullHttpRequest request;

    public NettyHttpRequest(FullHttpRequest request) {
        this.request = request;
    }

    @Override
    public String getHeader(String name) {
        return request.headers().get(name);
    }

    @Override
    public byte[] getBody() {
        ByteBuf content = request.content();
        int readable = content.readableBytes();

        if (readable == 0) {
            return new byte[0]; //пустое тело
        }

        byte[] bytes = new byte[readable];

        content.getBytes(content.readerIndex(), bytes);
        return bytes;
    }
}
