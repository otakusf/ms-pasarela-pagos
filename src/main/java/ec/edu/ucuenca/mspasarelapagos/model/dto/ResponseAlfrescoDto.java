package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
/**
 * Class dto object response alfresco
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class ResponseAlfrescoDto {
    /**
     * id code response
     */
    private String cod;
    /**
     * message of response of alfresco
     */
    private String mensaje;
    /**
     * id of response
     */
    private String id;
    /**
     * name of response
     */
    private String nombre;
}
