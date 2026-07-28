package server_pdr.utils.mail;

import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class MessageUtils {
    public static String HTML = "text/html; charset=utf-8";

    public static Message createMessage(Session session, String from, String name, String subject, String recipients, String content, String contentType) throws Exception {
        Message message = new MimeMessage(session);

        message.setFrom(new InternetAddress(from, name));

        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipients));

        message.setSubject(subject);

        message.setContent(content, contentType);

        return message;
    }

    public static Message createHtmlMessage(Session session, String from, String name, String subject, String recipients, String content) throws Exception {
        return createMessage(session, from, name, subject, recipients, content, HTML);
    }
}
