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
import server_pdr.config.ServerConfig;
import server_pdr.dao.QuestionDao;
import server_pdr.entity.Question;
import server_pdr.handler.HttpHandler;

import java.util.List;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Jdbi jdbi = Jdbi.create(ServerConfig.getDbUrl(), ServerConfig.getDbUser(), ServerConfig.getDbPassword());
        jdbi.installPlugin(new SqlObjectPlugin());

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

                        p.addLast(new HttpHandler(jdbi));
                    }
                });

        ChannelFuture f = b.bind(8080).sync();

        f.channel().closeFuture().sync();
        bossGroup.shutdownGracefully();
        workerGroup.shutdownGracefully();
    }
}
