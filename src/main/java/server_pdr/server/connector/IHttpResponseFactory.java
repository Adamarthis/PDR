package server_pdr.server.connector;

import java.lang.reflect.InvocationTargetException;

public interface IHttpResponseFactory {
    IHttpResponse create() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException;
}