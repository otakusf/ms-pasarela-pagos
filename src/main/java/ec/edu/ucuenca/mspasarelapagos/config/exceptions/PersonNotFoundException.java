package ec.edu.ucuenca.mspasarelapagos.config.exceptions;

public class PersonNotFoundException extends RuntimeException {
    public PersonNotFoundException(String message) {
        super(message);
    }
}
