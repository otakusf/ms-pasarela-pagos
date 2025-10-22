package ec.edu.ucuenca.mspasarelapagos.model.dto;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Class model object origin entity
 * 
 * @author david.penafiel
 * @version 1.0
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubOriginEmailConfigDTO {

    private Long idEmailConfig;

    private Boolean includeOriginEmail;

    private ProductVirtualKeyBodyDTO keyBody;
}
