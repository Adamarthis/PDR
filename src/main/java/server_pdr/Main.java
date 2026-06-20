package server_pdr;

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
import server_pdr.transaction.Executable;
import server_pdr.transaction.TransactionHandler;
import server_pdr.transaction.check.AbsolutePathCheck;
import server_pdr.transaction.transactions.GetAnswerTransaction;
import server_pdr.transaction.transactions.GetImageTransaction;
import server_pdr.transaction.transactions.GetQuestionTransaction;
import server_pdr.transaction.transactions.GetThemeTransaction;
import server_pdr.utils.file.FileUtils;

import java.util.HashMap;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Jdbi jdbi = Jdbi.create(DatabaseConfig.getDbUrl(), DatabaseConfig.getDbUser(), DatabaseConfig.getDbPassword());
        jdbi.installPlugin(new SqlObjectPlugin());

        TransactionHandler handler = new TransactionHandler();
        handler.register("GET", "/theme/{tid}", new GetThemeTransaction(jdbi));
        handler.register("GET", "/question/{qid}", new GetQuestionTransaction(jdbi));
        handler.register("GET", "/answer/{aid}", new GetAnswerTransaction(jdbi));
        handler.register("GET", "/image/{image_name}", new GetImageTransaction(FileUtils.allowed_directory, "images/"));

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
