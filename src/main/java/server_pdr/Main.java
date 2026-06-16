package server_pdr;

import com.mysql.cj.conf.ConnectionUrlParser.Pair;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import server_pdr.config.ServerConfig;
import server_pdr.dao.QuestionDao;
import server_pdr.entity.Question;
import server_pdr.handler.HttpHandler;
import server_pdr.transaction.TransactionHandler;
import server_pdr.transaction.transactions.TestTransaction;
import java.util.List;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Jdbi jdbi = Jdbi.create(ServerConfig.getDbUrl(), ServerConfig.getDbUser(), ServerConfig.getDbPassword());
        jdbi.installPlugin(new SqlObjectPlugin());

        TransactionHandler handler = new TransactionHandler();

        handler.register("GET", "/client/register/{login}/{password}", new TestTransaction(jdbi, "Hello, Vlad! 1"));
        handler.register("GET", "/question/{tid}/{qid}", new TestTransaction(jdbi, "Hello, Vlad! 2"));
        handler.register("GET", "/theme/{tid}", new TestTransaction(jdbi, "Hello, Vlad! 3"));
        handler.register("GET", "/answer/{tid}/{qid}/{aid}", new TestTransaction(jdbi, "Hello, Vlad! 4"));
        handler.register("GET", "/image/{image_path}", new TestTransaction(jdbi, "Hello, Vlad! 5"));

        handler.execute("GET", "/question/101/123");

        List<Question> questions = jdbi.withExtension(QuestionDao.class, QuestionDao::find_all);

        for (Question question : questions) {
            System.out.println(question);
        }

        EventLoopGroup bossGroup = new MultiThreadIoEventLoopGroup(1, NioIoHandler.newFactory());
        EventLoopGroup workerGroup = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());

        ServerBootstrap b = new ServerBootstrap();
        b.group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ChannelPipeline p = ch.pipeline();

                        p.addLast(new HttpServerCodec());

                        p.addLast(new HttpObjectAggregator(512 * 1024));

                        p.addLast(new HttpHandler(handler, jdbi));
                    }
                });

        ChannelFuture f = b.bind(8080).sync();

        f.channel().closeFuture().sync();
        bossGroup.shutdownGracefully();
        workerGroup.shutdownGracefully();
    }
}
