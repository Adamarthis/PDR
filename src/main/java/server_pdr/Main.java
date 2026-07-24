package server_pdr;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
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
import server_pdr.transaction.transactions.auth.GetSessionKey;
import server_pdr.transaction.transactions.auth.PostLoginTransaction;
import server_pdr.transaction.transactions.auth.PostRefreshTransaction;
import server_pdr.transaction.transactions.auth.PostRegisterTransaction;
import server_pdr.transaction.transactions.resources.delete.DeleteAnswerTransaction;
import server_pdr.transaction.transactions.resources.delete.DeleteImageTransaction;
import server_pdr.transaction.transactions.resources.delete.DeleteQuestionTransaction;
import server_pdr.transaction.transactions.resources.delete.DeleteThemeTransaction;
import server_pdr.transaction.transactions.resources.get.GetAnswerTransaction;
import server_pdr.transaction.transactions.resources.get.GetImageTransaction;
import server_pdr.transaction.transactions.resources.get.GetQuestionTransaction;
import server_pdr.transaction.transactions.resources.get.GetThemeTransaction;
import server_pdr.transaction.transactions.resources.post.PostAnswerTransaction;
import server_pdr.transaction.transactions.resources.post.PostImageTransaction;
import server_pdr.transaction.transactions.resources.post.PostQuestionTransaction;
import server_pdr.transaction.transactions.resources.post.PostThemeTransaction;
import server_pdr.transaction.transactions.resources.put.PutAnswerTransaction;
import server_pdr.transaction.transactions.resources.put.PutQuestionTransaction;
import server_pdr.transaction.transactions.resources.put.PutThemeTransaction;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

public class Main {
    //public static final SecretKey key = Jwts.SIG.HS256.key().build();
    public static final SecretKey key = Keys.hmacShaKeyFor("твой_очень_длинный_секретный_ключ_минимум_32_байта".getBytes(StandardCharsets.UTF_8));

    public static void main(String[] args) throws InterruptedException {
        Jdbi jdbi = Jdbi.create(DatabaseConfig.getDbUrl(), DatabaseConfig.getDbUser(), DatabaseConfig.getDbPassword());
        jdbi.installPlugin(new SqlObjectPlugin());

        TransactionHandler handler = new TransactionHandler();

        //get
        handler.register("GET", "/theme/{tid}", new GetThemeTransaction(jdbi));
        handler.register("GET", "/question/{qid}", new GetQuestionTransaction(jdbi));
        handler.register("GET", "/answer/{aid}", new GetAnswerTransaction(jdbi));
        handler.register("GET", "/image/{image_name}", new GetImageTransaction());

        //post
        handler.register("POST", "/question", new PostQuestionTransaction(jdbi));
        handler.register("POST", "/answer", new PostAnswerTransaction(jdbi));
        handler.register("POST", "/theme", new PostThemeTransaction(jdbi));
        handler.register("POST", "/image", new PostImageTransaction());

        //put
        handler.register("PUT", "/answer/{aid}", new PutAnswerTransaction(jdbi));
        handler.register("PUT", "/question/{qid}", new PutQuestionTransaction(jdbi));
        handler.register("PUT", "/theme/{tid}", new PutThemeTransaction(jdbi));

        //delete
        handler.register("DELETE", "/answer/{aid}", new DeleteAnswerTransaction(jdbi));
        handler.register("DELETE", "/question/{qid}", new DeleteQuestionTransaction(jdbi));
        handler.register("DELETE", "/theme/{tid}", new DeleteThemeTransaction(jdbi));
        handler.register("DELETE", "/image/{image_path}", new DeleteImageTransaction());

        //auth
        handler.register("POST", "/refresh", new PostRefreshTransaction(jdbi, 60 * 60, Main.key));//Возможно сделать POST-командой
        handler.register("POST", "/login", new PostLoginTransaction(jdbi,60 * 60 * 24));
        handler.register("POST", "/register", new PostRegisterTransaction(60 * 60 * 24, "name", "password", "role", jdbi));

        //test - debug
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
