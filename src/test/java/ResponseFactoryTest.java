import io.netty.handler.codec.http.FullHttpResponse;
import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;
import server_pdr.server.connector.connectors.NettyHttpResponse;
import server_pdr.server.connector.connectors.HttpResponseFactory;

import java.lang.reflect.InvocationTargetException;

public class ResponseFactoryTest {
    public static void main(String[] args) {
        IHttpResponseFactory factory = new HttpResponseFactory<>(NettyHttpResponse.class);

        try {
            IHttpResponse response = factory.create().setCode(200).setMessage("OK");

            NettyHttpResponse nettyResponse = (NettyHttpResponse) response;
            FullHttpResponse fullResponse = nettyResponse.build();

            System.out.println(fullResponse.status());
        } catch (NoSuchMethodException | InvocationTargetException | InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
