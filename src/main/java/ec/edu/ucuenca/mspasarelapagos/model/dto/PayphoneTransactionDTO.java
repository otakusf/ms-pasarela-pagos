package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Class dto object payphone transaction
 * @author jonnathan.valdez
 * @version 1.0
 */
@Setter
@Getter
@AllArgsConstructor
public class PayphoneTransactionDTO {
    /**
     * Amount of transaction
     */
    Double amount;
    /**
     * Client transaction id
     */
    String clientTxId;
}
