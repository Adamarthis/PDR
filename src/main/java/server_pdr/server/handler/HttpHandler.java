package server_pdr.server.handler;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import server_pdr.transaction.TransactionHandler;
import server_pdr.utils.http.NettyErrorResponseUtils;

public class HttpHandler extends SimpleChannelInboundHandler<FullHttpRequest> {
    private final TransactionHandler handler;

    public HttpHandler(TransactionHandler handler) {
        this.handler = handler;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {
        final String method = request.method().toString();
        final String path = request.uri();

        FullHttpResponse response = handler.execute(method, path, request);

        if (response != null) {
            ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
        }
        else {
            ctx.writeAndFlush(NettyErrorResponseUtils.createNotFoundResponse("Resource is not exists")).addListener(ChannelFutureListener.CLOSE);
        }
    }
}
