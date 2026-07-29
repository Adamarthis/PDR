package server_pdr.mail.transport;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;

public interface IMailTransport extends AutoCloseable {
    void connect() throws MessagingException;

    boolean isConnected();

    void send(Message message) throws MessagingException, TransportUnconnectedException;

    Session getSession();

    @Override
    void close() throws MessagingException;
}