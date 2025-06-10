package ec.edu.ucuenca.mspasarelapagos.model.dto;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AutoDiscountConfigDTO {

    private Boolean blockDiscount;
    private String couponCode;
}
