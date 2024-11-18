package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Class dto object type coupon
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
public class TypeCouponDto {
    /**
     * id of type coupon
     */
    private Long idTypeCoupon;
    /**
     * description of type coupon
     */
    @NotNull
    private String description;
}
