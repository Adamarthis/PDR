package server_pdr.server.connector.connectors;

import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;

import java.lang.reflect.InvocationTargetException;

@Deprecated
public class NettyHttpResponseFactory implements IHttpResponseFactory {
    @Override
    public IHttpResponse create() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        return NettyHttpResponse.class.getDeclaredConstructor().newInstance();
    }
}
