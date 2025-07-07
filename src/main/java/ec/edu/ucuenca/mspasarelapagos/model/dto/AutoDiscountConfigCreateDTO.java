package ec.edu.ucuenca.mspasarelapagos.model.dto;

import java.util.Map;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class dto bill data dto by return the bill to be created.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AutoDiscountConfigCreateDTO {

    // The idea of this is to later add more attributes outside the body.

    @NotNull(message = "productBody parameter is required")
    private Map<String, Object> productBody;
}
