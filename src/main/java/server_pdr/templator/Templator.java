package server_pdr.templator;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

public class Templator {
    private final TemplateEngine engine;

    public Templator() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");

        this.engine = new TemplateEngine();
        this.engine.setTemplateResolver(resolver);
    }

    public String parse(String name, Context context) {
        return this.engine.process(name, context);
    }

    public String parse(ITemplate template) {
        return this.engine.process(template.getName(), template.getContext());
    }
}
