package ec.edu.ucuenca.mspasarelapagos.config.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class MicroserviceCommunicationException extends RuntimeException {
    private final HttpStatus status;

    /**
     * Exception handling in communication with external microservices for PasarelaPagos
     * @param message
     */
    
    public MicroserviceCommunicationException(String message) {
        super(message);
        this.status = HttpStatus.SERVICE_UNAVAILABLE;
    }

    public MicroserviceCommunicationException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
