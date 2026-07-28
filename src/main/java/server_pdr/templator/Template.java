package server_pdr.templator;

import org.thymeleaf.context.Context;

public class Template implements ITemplate{
    protected Context context;
    protected String name;

    public Template(String name) {
        this.context = new Context();
        this.name = name;
    }

    @Override
    public void setAttribute(String name, Object value) {
        this.context.setVariable(name, value);
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public Context getContext() {
        return this.context;
    }
}