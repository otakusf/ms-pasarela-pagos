package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class dto ApiResDto by receive the response of the different services.
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApiResDto {
    /**
     * Status of the response api.
     */
    private String status;
    /**
     * Message of the response api.
     */
    private String message;
    /**
     * Object of the response api.
     */
    private Object objeto;
}