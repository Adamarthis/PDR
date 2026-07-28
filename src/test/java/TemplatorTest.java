import server_pdr.mail.builder.MessageBuilder;
import server_pdr.templator.Template;
import server_pdr.templator.Templator;

import java.time.Instant;

public class TemplatorTest {
    public static void main(String[] args) {
        Templator templator = new Templator();

        Template template = new Template("test");
        template.setAttribute("name", "нубик228");
        template.setAttribute("link", "https://www.google.com");
        template.setAttribute("time", Instant.now().toString());

        System.out.println(templator.parse(template));
    }
}
