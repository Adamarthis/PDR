package server_pdr.mail.builder;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.UnsupportedEncodingException;

public class MessageBuilder implements IMessageBuilder {
    private final Message message;

    public MessageBuilder(Session session) {
        this.message = new MimeMessage(session);
    }

    @Override
    public IMessageBuilder setFrom(String from, String name) throws UnsupportedEncodingException, MessagingException {
        this.message.setFrom(new InternetAddress(from, name));

        return this;
    }

    @Override
    public IMessageBuilder setSubject(String subject) throws MessagingException {
        this.message.setSubject(subject);

        return this;
    }

    @Override
    public IMessageBuilder setRecipients(Message.RecipientType type, String recipients) throws MessagingException {
        this.message.setRecipients(type, InternetAddress.parse(recipients));

        return this;
    }

    @Override
    public IMessageBuilder setContent(String content, String contentType) throws MessagingException {
        this.message.setContent(content, contentType);

        return this;
    }

    @Override
    public Message build() {
        return this.message;
    }
}
