package ec.edu.ucuenca.mspasarelapagos.config.exceptions;

import ec.edu.ucuenca.mspasarelapagos.model.dto.TransactionErrorResponse;
import ec.edu.ucuenca.mspasarelapagos.model.exception.ErrorResponse;
import ec.edu.ucuenca.mspasarelapagos.model.exception.PersonNotFound;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.BadRequestException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.nio.file.AccessDeniedException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @Autowired
        MessageSource messageSource;

        /**
         * Methods that handle exceptions
         * 
         * @param exception
         * @param webRequest
         * @return
         */

        @ExceptionHandler(BadRequestException.class)
        public ResponseEntity<ErrorResponse> handleBadRequestException(Exception exception, WebRequest webRequest) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.BAD_REQUEST)
                                .ex(exception)
                                .message("Bad request error")
                                .data(webRequest)
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleException(Exception exception, WebRequest webRequest) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                                .ex(exception)
                                .message("Error interno del servidor")
                                .data(webRequest)
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException exception,
                        WebRequest webRequest) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.FORBIDDEN)
                                .ex(exception)
                                .message("Acceso denegado")
                                .data(webRequest)
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
        }

        @ExceptionHandler(PersonNotFound.class)
        public ResponseEntity<ErrorResponse> personNotFoundExeption(PersistenceException ex, WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.NOT_FOUND)
                                .message(ex.getMessage())
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }

        @ExceptionHandler(OrderTransactionException.class)
        public ResponseEntity<TransactionErrorResponse> handleCustomException(
                        OrderTransactionException ex,
                        WebRequest request) {

                // Get locale from request (resolved from Accept-Language header)
                Locale locale = request.getLocale();

                // Localize the error message
                String localizedMessage = messageSource.getMessage(
                                "error." + ex.getErrorCode(),
                                null,
                                locale);

                // Build response
                TransactionErrorResponse response = new TransactionErrorResponse(ex.getErrorCode(), localizedMessage,
                                ex.getStep());

                return new ResponseEntity<>(response, ex.getStatus());
        }

        @ExceptionHandler(MicroserviceCommunicationException.class)
        public ResponseEntity<ErrorResponse> handleMicroserviceCommunicationException(
                        MicroserviceCommunicationException ex,
                        WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(ex.getStatus())
                                .message(ex.getMessage())
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, ex.getStatus());
        }

        @ResponseStatus(HttpStatus.BAD_REQUEST)
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
                Map<String, String> errors = new HashMap<>();
                ex.getBindingResult().getAllErrors().forEach(error -> {
                        String fieldName = ((FieldError) error).getField();
                        String errorMessage = error.getDefaultMessage();
                        errors.put(fieldName, errorMessage);
                });
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.BAD_REQUEST)
                                .ex(ex)
                                .message("Validation failed")
                                .data(errors)
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        @ExceptionHandler(EntityNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleEntityNotFoundException(EntityNotFoundException ex,
                        WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.NOT_FOUND)
                                .ex(ex)
                                .message("Entity not found")
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }

        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(DataIntegrityViolationException ex,
                        WebRequest request) {
                // Extrae solo el 'Detail' del mensaje de error
                String detailedMessage = ex.getMostSpecificCause().getMessage();
                String detail = null;
                if (detailedMessage.contains("Detail:")) {
                        detail = detailedMessage.substring(detailedMessage.indexOf("Detail:") + 8).trim();
                }

                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.CONFLICT)
                                .message("Error de integridad de datos.")
                                .data(detail) // Incluye solo el detalle del error
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
        }

        @ExceptionHandler(OptimisticLockException.class)
        public ResponseEntity<ErrorResponse> handleOptimisticLockException(OptimisticLockException ex,
                        WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.CONFLICT)
                                .ex(ex)
                                .message("Optimistic lock exception")
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
        }

        @ExceptionHandler(TransactionSystemException.class)
        public ResponseEntity<ErrorResponse> handleTransactionSystemException(TransactionSystemException ex,
                        WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                                .ex(ex)
                                .message("Transaction system exception")
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @ExceptionHandler(PersistenceException.class)
        public ResponseEntity<ErrorResponse> handlePersistenceException(PersistenceException ex, WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                                .ex(ex)
                                .message("Persistence exception")
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex,
                        WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.BAD_REQUEST)
                                .ex(ex)
                                .message("Malformed JSON request")
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
        public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupportedException(
                        HttpRequestMethodNotSupportedException ex, WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.METHOD_NOT_ALLOWED)
                                .ex(ex)
                                .message("HTTP method not supported")
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.METHOD_NOT_ALLOWED);
        }

        @ExceptionHandler(NoHandlerFoundException.class)
        public ResponseEntity<ErrorResponse> handleNoHandlerFoundException(NoHandlerFoundException ex,
                        WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.NOT_FOUND)
                                .ex(ex)
                                .message("No handler found for the request")
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }

        @ExceptionHandler(ConstraintViolationException.class)
        public ResponseEntity<ErrorResponse> handleConstraintViolationException(ConstraintViolationException ex,
                        WebRequest request) {
                Map<String, String> errors = new HashMap<>();
                ex.getConstraintViolations().forEach(violation -> {
                        String fieldName = violation.getPropertyPath().toString();
                        String errorMessage = violation.getMessage();
                        errors.put(fieldName, errorMessage);
                });
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.BAD_REQUEST)
                                .message("Constraint violation")
                                .data(errors)
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        @ExceptionHandler(Throwable.class)
        public ResponseEntity<ErrorResponse> handleGenericException(Throwable ex, WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                                .ex((Exception) ex)
                                .message("Unexpected error")
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex,
                        WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.BAD_REQUEST)
                                .ex(ex)
                                .message("Invalid argument: " + ex.getMessage())
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        @ExceptionHandler(MapperException.class)
        public ResponseEntity<ErrorResponse> handleMapperException(MapperException ex, WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(ex.getStatus())
                                .message(ex.getMessage())
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, ex.getStatus());
        }

        @ExceptionHandler(RuntimeException.class)
        public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex, WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                                .ex(ex)
                                .message("An internal server error has occurred.")
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        @ExceptionHandler(PasarelaPagosException.class)
        public ResponseEntity<ErrorResponse> handlePasarelaException(PasarelaPagosException ex, WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(ex.getStatus())
                                .message(ex.getMessage())
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, ex.getStatus());
        }

        @ExceptionHandler(NoPendingPaymentsException.class)
        public ResponseEntity<ErrorResponse> handleNoPendingPaymentsException(NoPendingPaymentsException ex,
                        WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.NOT_FOUND)
                                .message(ex.getMessage())
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }

        /**
         * Maneja la excepción cuando no se encuentra información de la persona.
         */
        @ExceptionHandler(PersonNotFoundException.class)
        public ResponseEntity<ErrorResponse> handlePersonNotFoundException(PersonNotFoundException ex,
                        WebRequest request) {
                ErrorResponse errorResponse = ErrorResponse.builder()
                                .httpStatus(HttpStatus.NOT_FOUND)
                                .message(ex.getMessage())
                                .data(request.getDescription(false))
                                .build();
                return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }

        @ExceptionHandler(MethodArgumentTypeMismatchException.class)
        public ResponseEntity<Map<String, String>> handleTypeMismatch(
                        MethodArgumentTypeMismatchException ex) {

                System.out.println(ex);

                Map<String, String> error = new HashMap<>();
                error.put("error", "Invalid parameter type");

                return ResponseEntity.badRequest().body(error);
        }
}
