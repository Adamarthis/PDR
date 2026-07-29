package server_pdr.mail.transport;

public class TransportUnconnectedException extends IllegalStateException {
    public TransportUnconnectedException(String message) {
        super(message);
    }
}
