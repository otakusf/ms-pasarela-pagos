package ec.edu.ucuenca.mspasarelapagos.model.dto;

import java.math.BigInteger;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * Class dto object plataform pay
 * 
 * @author jonnathan.valdez, mayra.llanos
 * @version 1.0
 */
@Data
@AllArgsConstructor
@Builder
public class PaymentReportDetailDTO {

    private Long orderId;
    private String bannerOrderNumber;
    private String refNumber;
    private String accountHolderName;
    private String accountHolderDocumentNumber;
    private String voucherNumber;
}
