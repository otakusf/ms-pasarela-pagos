package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.*;

import java.math.BigInteger;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayphoneRecordDTO {

    private Long id;

    private Long idPaymentOrder;
    private BigInteger idPayphone;

    private String clientTxId;

    private Map<String, Object> payphoneRes;
}
