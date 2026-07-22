package server_pdr.server.handler;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import server_pdr.server.connector.IHttpRequest;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.server.connector.connectors.HttpResponseFactory;
import server_pdr.server.connector.connectors.NettyHttpRequest;
import server_pdr.server.connector.connectors.NettyHttpResponse;
import server_pdr.transaction.TransactionHandler;
import server_pdr.utils.http.NettyErrorResponseUtils;

@Deprecated
public class HttpHandler extends SimpleChannelInboundHandler<FullHttpRequest> {
    private final TransactionHandler handler;
    private final IHttpResponseFactory responseFactory = new HttpResponseFactory<>(NettyHttpResponse.class);

    public HttpHandler(TransactionHandler handler) {
        this.handler = handler;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {
        final String method = request.method().toString();
        final String path = request.uri();

        try {
            IHttpResponse raw_response = handler.execute(method, path, new NettyHttpRequest(request), responseFactory);

            if (raw_response != null) {
                FullHttpResponse response = ((NettyHttpResponse) raw_response).build();
                ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
            }
            else {
                ctx.writeAndFlush(NettyErrorResponseUtils.createNotFoundResponse("Resource is not exists")).addListener(ChannelFutureListener.CLOSE);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
