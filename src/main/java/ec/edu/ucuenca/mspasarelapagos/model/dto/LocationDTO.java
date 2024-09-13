package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LocationDTO {
    private Integer locationId;    
    private String name;
    private LocationDTO parent;
    private Integer depth;  
}
