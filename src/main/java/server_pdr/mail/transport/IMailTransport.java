package server_pdr.mail.transport;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;

public interface IMailTransport extends AutoCloseable {
    void connect() throws MessagingException;

    boolean isConnected();

    void send(Message message) throws MessagingException, TransportUnconnectedException;

    @Override
    void close() throws MessagingException;
}