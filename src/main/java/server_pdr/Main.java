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
import server_pdr.database.dao.SessionDao;
import server_pdr.database.entity.Session;
import server_pdr.server.handler.HttpHandler;
import server_pdr.transaction.TransactionHandler;
import server_pdr.transaction.transactions.*;
import server_pdr.utils.file.FileUtils;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

public class Main {
    public static final SecretKey key = Jwts.SIG.HS256.key().build();

    public static void main(String[] args) throws InterruptedException {
        String token = Jwts.builder()
                .subject("101") //айди аккаунта
                .issuedAt(new Date()) //когда выдали
                .expiration(new Date(System.currentTimeMillis() + 60000)) //когда умрёт
                .claim("role", "admin") //роль
                .signWith(key) //подпись ключом
                .compact(); //создать токен

        System.out.println(token); //вывод токена

        Jdbi jdbi = Jdbi.create(DatabaseConfig.getDbUrl(), DatabaseConfig.getDbUser(), DatabaseConfig.getDbPassword());
        jdbi.installPlugin(new SqlObjectPlugin());
        TransactionHandler handler = new TransactionHandler();
        handler.register("GET", "/theme/{tid}", new GetThemeTransaction(jdbi));
        handler.register("GET", "/question/{qid}", new GetQuestionTransaction(jdbi));
        handler.register("GET", "/answer/{aid}", new GetAnswerTransaction(jdbi));
        handler.register("GET", "/image/{image_name}", new GetImageTransaction(FileUtils.allowed_directory, "images/"));
        handler.register("GET", "/refresh", new GetRefreshTransaction(jdbi, 60, key));

        jdbi.useExtension(SessionDao.class, dao -> dao.insert("12321", 1, "admin", Instant.now(), Instant.now().plusSeconds(120), false));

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

                        p.addLast(new HttpHandler(handler));
                    }
                });

        ChannelFuture f = b.bind(8080).sync();

        f.channel().closeFuture().sync();
        bossGroup.shutdownGracefully();
        workerGroup.shutdownGracefully();
    }
}
