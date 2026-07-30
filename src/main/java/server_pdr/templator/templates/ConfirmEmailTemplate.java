package server_pdr.templator.templates;

import server_pdr.templator.Template;

public class ConfirmEmailTemplate extends Template {
    public ConfirmEmailTemplate(String name, String code, int minutes) {
        super("confirm_email");

        setAttribute("name", name);
        setAttribute("code", code);
        setAttribute("minutes", minutes);
    }
}
