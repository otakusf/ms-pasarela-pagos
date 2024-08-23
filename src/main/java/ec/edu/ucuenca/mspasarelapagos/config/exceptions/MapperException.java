package ec.edu.ucuenca.mspasarelapagos.config.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class MapperException extends RuntimeException{

    private final HttpStatus status;

    /**
     * Exception handling in mappers for PasarelaPagos
     */

    public MapperException(String message) {
        super(message);
        this.status = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public MapperException(String message, Throwable cause) {
        super(message, cause);
        this.status = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public MapperException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
