package ec.edu.ucuenca.mspasarelapagos.model.exception;

public class PersonNotFound extends RuntimeException {
    public PersonNotFound(String mensaje) {
        super(mensaje);
    }
}
