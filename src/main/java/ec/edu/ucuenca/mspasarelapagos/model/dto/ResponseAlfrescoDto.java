package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ResponseAlfrescoDto {
    private String cod;
    private String mensaje;
    private String id;
    private String nombre;
}
