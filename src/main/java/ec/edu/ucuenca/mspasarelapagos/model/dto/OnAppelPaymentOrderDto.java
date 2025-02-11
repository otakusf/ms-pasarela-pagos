package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OnAppelPaymentOrderDto {
    /**
     * Id payment order
     */
    private Long idPaymentOrder;
    /**
     * Observation by reject payment
     */
    private String observation;
}
