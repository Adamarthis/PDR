package server_pdr.mail.builder;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.AddressException;

import java.io.UnsupportedEncodingException;

public interface IMessageBuilder {
    IMessageBuilder setFrom(String from, String name) throws UnsupportedEncodingException, MessagingException;
    IMessageBuilder setSubject(String subject) throws MessagingException;
    IMessageBuilder setRecipients(Message.RecipientType type, String recipients) throws MessagingException;
    IMessageBuilder setContent(String content, String contentType) throws MessagingException;
    Message build();
}
