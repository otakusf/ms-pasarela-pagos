package ec.edu.ucuenca.mspasarelapagos.model.dto;

import java.util.Map;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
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
public class AutoDiscountConfigCreateDTO {
    @NotNull(message = "blockDiscount paramenter is required")
    private Boolean blockDiscount;

    @NotNull(message = "productBody parameter is required")
    private Map<String, Object> productBody;
}
