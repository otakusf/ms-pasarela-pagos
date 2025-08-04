package ec.edu.ucuenca.mspasarelapagos.model.projections;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class dto ApiResDto by receive the response of the different services.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BreakPaymentProjection {
    private Long paymentOrderId;
    private Long paymentId;
}