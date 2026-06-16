package server_pdr.server.handler;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import io.netty.util.CharsetUtil;
import org.jdbi.v3.core.Jdbi;
import server_pdr.database.dao.QuestionDao;
import server_pdr.database.entity.Question;
import server_pdr.transaction.TransactionHandler;

import java.util.List;

public class HttpHandler extends SimpleChannelInboundHandler<FullHttpRequest> {
    private final TransactionHandler handler;
    private final Jdbi jdbi;

    public HttpHandler(TransactionHandler handler, Jdbi jdbi) {
        this.handler = handler;
        this.jdbi = jdbi;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {
        final String method = request.method().toString();
        final String path = request.uri();

        handler.execute(method, path, request);

        List<Question> questions = jdbi.withExtension(QuestionDao.class, QuestionDao::find_all);

        StringBuilder builder = new StringBuilder();

        for (Question question : questions) {
            builder.append(question).append("\n");
        }

        FullHttpResponse response = new DefaultFullHttpResponse(
                HttpVersion.HTTP_1_1,
                HttpResponseStatus.OK,
                Unpooled.copiedBuffer(request.method() + " " + request.uri() + "\n" + builder, CharsetUtil.UTF_8)
        );

        response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/plain; charset=UTF-8");

        ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
    }
}
