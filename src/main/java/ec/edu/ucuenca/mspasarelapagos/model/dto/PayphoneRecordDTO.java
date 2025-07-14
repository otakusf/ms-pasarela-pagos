package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Builder;
import java.math.BigInteger;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
