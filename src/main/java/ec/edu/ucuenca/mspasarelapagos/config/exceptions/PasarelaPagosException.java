package ec.edu.ucuenca.mspasarelapagos.config.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class PasarelaPagosException extends RuntimeException {

    private final HttpStatus status;

    public PasarelaPagosException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

}
