package server_pdr;

import com.github.scribejava.apis.GoogleApi20;
import com.github.scribejava.core.builder.ServiceBuilder;
import io.jsonwebtoken.security.Keys;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;

import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import server_pdr.configs.DatabaseConfig;
import server_pdr.configs.EmailConfig;
import server_pdr.configs.OAuthConfig;
import server_pdr.enums.Role;
import server_pdr.mail.transport.MailTransport;
import server_pdr.server.handler.HttpHandler;
import server_pdr.templator.Templator;
import server_pdr.transaction.TransactionHandler;
import server_pdr.transaction.schema.params.RedirectParam;
import server_pdr.transaction.schema.params.SingleParam;
import server_pdr.transaction.transactions.auth.*;
import server_pdr.transaction.transactions.auth.login.LoginWith;
import server_pdr.transaction.transactions.auth.login.PostLoginTransaction;
import server_pdr.transaction.transactions.auth.oauth.GetOAuthUri;
import server_pdr.transaction.transactions.auth.oauth.OAuthTransaction;
import server_pdr.transaction.transactions.auth.oauth.PostOAuthLogin;
import server_pdr.transaction.transactions.auth.registration.PostRegisterConfirmTransaction;
import server_pdr.transaction.transactions.auth.registration.PostRegisterCreateTransaction;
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
import server_pdr.transaction.transactions.test.TestTransaction;
import server_pdr.utils.pathParams.RedirectMapUtils;
import server_pdr.utils.mail.MailSessionUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

public class Main {
    //public static final SecretKey key = Jwts.SIG.HS256.key().build();
    public static final SecretKey key = Keys.hmacShaKeyFor("твой_очень_длинный_секретный_ключ_минимум_32_байта".getBytes(StandardCharsets.UTF_8));
    public static final Templator templator = new Templator();

    public static void main(String[] args) throws InterruptedException, MessagingException {
        final String mailName = EmailConfig.getName(), mailFrom = EmailConfig.getFrom(), mailPassword = EmailConfig.getPassword();

        Session session = MailSessionUtils.auth(EmailConfig.getProperties(), mailFrom, mailPassword);
        MailTransport transport = new MailTransport(session);
        transport.connect();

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
        handler.register("POST", "/auth/refresh", new PostRefreshTransaction(jdbi, 60 * 60, Main.key));//Возможно сделать POST-командой
        handler.register("POST", "/auth/login/name", new PostLoginTransaction(jdbi,60 * 60 * 24, LoginWith.NAME));
        handler.register("POST", "/auth/login/email", new PostLoginTransaction(jdbi,60 * 60 * 24, LoginWith.EMAIL));
        handler.register("POST", "/auth/register", new PostAdminRegisterTransaction(60 * 60 * 24, "name", "email", "password", "role", jdbi));
        handler.register("POST", "/auth/register/create", new PostRegisterCreateTransaction("name", "email", "password", 60 * 2, 60 * 15, 3, jdbi, transport, mailName, mailFrom, templator));
        handler.register("POST", "/auth/register/confirm", new PostRegisterConfirmTransaction("email", "code", Role.CLIENT, 60 * 60 * 24, jdbi));

        //oauth
        ServiceBuilder builder = new ServiceBuilder()
                .apiKey(OAuthConfig.getClientId())
                .apiSecret(OAuthConfig.getClientSecret())
                .scope(OAuthConfig.getScope());

        handler.register("GET", "/oauth/google/uri", new GetOAuthUri(builder, GoogleApi20.instance(), 60 * 15, jdbi), RedirectMapUtils.parse(new SingleParam("redirect_uri")));
        handler.register("POST", "/oauth/google/login", new PostOAuthLogin(builder, GoogleApi20.instance(), OAuthConfig.getUrl(), 60 * 60 * 24, Role.CLIENT,"code", "state", jdbi));
        handler.register("GET", "/auth/google/callback", new OAuthTransaction(), RedirectMapUtils.parse(new SingleParam("state"), new SingleParam("code")));

        //test - debug
        handler.register("GET", "/create/{id}/{role}/{delay}", new GetSessionKey(jdbi));
        handler.register("GET", "/test", new TestTransaction(), RedirectMapUtils.parse(new SingleParam("name"), new RedirectParam("id", "client_id")));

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
