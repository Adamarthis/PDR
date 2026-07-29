import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.MimeMessage;
import server_pdr.configs.EmailConfig;
import server_pdr.mail.builder.MessageBuilder;
import server_pdr.mail.transport.MailTransport;
import server_pdr.templator.Templator;
import server_pdr.templator.templates.ConfirmEmailTemplate;
import server_pdr.utils.http.ContentType;
import server_pdr.utils.mail.MailSessionUtils;

import java.io.UnsupportedEncodingException;
import java.time.Instant;
import java.util.Properties;

public class SendEmailTest {
    public static Templator templator = new Templator();

    public static void main(String[] args) {
        Properties properties = EmailConfig.getProperties();

        String from = EmailConfig.getFrom(), name = EmailConfig.getName(), password = EmailConfig.getPassword();

        Session session = MailSessionUtils.auth(properties, from, password);

        ConfirmEmailTemplate template = new ConfirmEmailTemplate("Adam Kovalchuk", "https://www.donnu.edu.ua/uk/", Instant.now());

        MessageBuilder builder = new MessageBuilder(session);

        try (MailTransport transport = new MailTransport(session)) {
            transport.connect();

            Message message = builder
                    .setFrom(from, name)
                    .setRecipients("ivankapkan2007@gmail.com")//adam.kovalchuk228@gmail.com
                    .setSubject("Привет")
                    .setContent(templator.parse(template), ContentType.HTML)
                    .build();

            transport.send(message);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }
}
