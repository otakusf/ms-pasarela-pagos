package ec.edu.ucuenca.mspasarelapagos.config.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import org.springframework.http.HttpStatus;

@Getter
@Setter
@AllArgsConstructor
public class OrderTransactionException extends RuntimeException {

    private final String errorCode;
    private final String defaultMessage;
    private final String step;
    private final HttpStatus status;

}
