package server_pdr.templator.templates;

import server_pdr.templator.Template;

import java.time.Instant;

public class ConfirmEmailTemplate extends Template {
    public ConfirmEmailTemplate(String name, String link, Instant time) {
        super("test");

        setAttribute("name", name);
        setAttribute("link", link);
        setAttribute("time", time.toString());
    }
}
