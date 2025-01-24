package ec.edu.ucuenca.mspasarelapagos.config.exceptions;

public class NoPendingPaymentsException extends RuntimeException{
    public NoPendingPaymentsException(String message) {
        super(message);
    }
}
