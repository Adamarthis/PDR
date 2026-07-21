package server_pdr.server.connector.connectors;

import server_pdr.server.connector.IHttpResponse;
import server_pdr.server.connector.IHttpResponseFactory;

import java.lang.reflect.InvocationTargetException;

public class HttpResponseFactory<T extends IHttpResponse> implements IHttpResponseFactory {
    private final Class<T> clazz;

    public HttpResponseFactory(Class<T> clazz) {
        this.clazz = clazz;
    }

    @Override
    public IHttpResponse create() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        return clazz.getDeclaredConstructor().newInstance();
    }
}
