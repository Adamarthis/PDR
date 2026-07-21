package server_pdr;

import io.jsonwebtoken.Jwts;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import server_pdr.configs.DatabaseConfig;
import server_pdr.server.handler.HttpHandler;
import server_pdr.transaction.TransactionHandler;
import server_pdr.transaction.transactions.*;
import server_pdr.utils.auth.PasswordUtils;

import javax.crypto.SecretKey;

public class Main {
    public static final SecretKey key = Jwts.SIG.HS256.key().build();

    public static void main(String[] args) throws InterruptedException {
        System.out.println(PasswordUtils.hash("123456", 12));

        Jdbi jdbi = Jdbi.create(DatabaseConfig.getDbUrl(), DatabaseConfig.getDbUser(), DatabaseConfig.getDbPassword());
        jdbi.installPlugin(new SqlObjectPlugin());

        //jdbi.useExtension(SessionDao.class, dao -> dao.insert("123", 1, "admin", Instant.now(), Instant.now().plusSeconds(60 * 60), false));

        TransactionHandler handler = new TransactionHandler();
        handler.register("GET", "/theme/{tid}", new GetThemeTransaction(jdbi));
        handler.register("GET", "/question/{qid}", new GetQuestionTransaction(jdbi));
        handler.register("GET", "/answer/{aid}", new GetAnswerTransaction(jdbi));
        handler.register("GET", "/image/{image_name}", new GetImageTransaction());
        handler.register("POST", "/refresh", new PostRefreshTransaction(jdbi, 60 * 5, Main.key));//Возможно сделать POST-командой
        handler.register("POST", "/login", new PostLoginTransaction(jdbi, 60 * 60 * 24));
        handler.register("POST", "/register", new PostRegisterTransaction(60 * 60 * 24, "name", "password", "role", jdbi));

        handler.register("GET", "/create/{id}/{role}/{delay}", new GetSessionKey(jdbi));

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
                        p.addLast(new HttpObjectAggregator(1024 * 1024));
                        p.addLast(new HttpHandler(handler));
                    }
                });

        ChannelFuture f = b.bind(8080).sync();

        f.channel().closeFuture().sync();
        bossGroup.shutdownGracefully();
        workerGroup.shutdownGracefully();
    }
}
