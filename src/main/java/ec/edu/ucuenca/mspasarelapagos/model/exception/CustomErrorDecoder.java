package ec.edu.ucuenca.mspasarelapagos.model.exception;

import feign.Response;
import feign.codec.ErrorDecoder;

public class CustomErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultErrorDecoder = new Default();

    @Override
    public Exception decode(String s, Response response) {
        if (response.status() == 400) {
            String mensajeError = "No se encuentra la persona con la identificación proporcionada.";
            return new PersonNotFound(mensajeError);
        }
        return defaultErrorDecoder.decode("getNaturalPersonById", response);
    }
}
