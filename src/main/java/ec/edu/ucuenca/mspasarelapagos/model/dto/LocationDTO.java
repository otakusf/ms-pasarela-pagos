package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
/**
 * Class dto object location
 * @author jonnathan.valdez
 * @version 1.0
 */
@Getter
@Setter
@NoArgsConstructor
public class LocationDTO {
    /**
     * id location
     */
    private Integer locationId;
    /**
     * name location
     */
    private String name;
    /**
     * parent location
     */
    private LocationDTO parent;
    /**
     * Department
     */
    private Integer depth;  
}
