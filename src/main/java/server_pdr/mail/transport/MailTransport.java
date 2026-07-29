package server_pdr.mail.transport;

import jakarta.mail.*;

public class MailTransport implements IMailTransport {
    private final Session session;
    private final Transport transport;

    public MailTransport(Session session, String protocol) throws NoSuchProviderException {
        this.session = session;
        this.transport = session.getTransport(protocol);
    }

    public MailTransport(Session session) throws NoSuchProviderException {
        this(session, "smtp");
    }

    @Override
    public void connect() throws MessagingException {
        this.transport.connect();
    }

    @Override
    public boolean isConnected() {
        return this.transport.isConnected();
    }

    @Override
    public void send(Message message) throws MessagingException, TransportUnconnectedException {
        if (!transport.isConnected()) {
            throw new TransportUnconnectedException("Send message error. Transport is not connected");
        }

        this.transport.sendMessage(message, message.getAllRecipients());
    }

    @Override
    public Session getSession() {
        return this.session;
    }

    @Override
    public void close() throws MessagingException {
        if (transport.isConnected()) {
            transport.close();
        }
    }
}
