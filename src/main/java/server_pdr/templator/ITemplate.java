package server_pdr.templator;

import org.thymeleaf.context.Context;

public interface ITemplate {
    void setAttribute(String name, Object value);

    String getName();

    Context getContext();
}
