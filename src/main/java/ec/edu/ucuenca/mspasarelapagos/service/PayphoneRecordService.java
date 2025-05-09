package ec.edu.ucuenca.mspasarelapagos.service;

import java.util.List;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PayphoneRecordDTO;

/**
 * Class service to Payphone
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
public interface PayphoneRecordService {
    /**
     * Method to confirm a transaction to pay in payphone
     * 
     * @param transactionId       the ID of the transaction
     * @param clientTransactionId the client transaction ID
     * @param authToken           the authentication token
     * @return String the confirmation result
     */
    public List<PayphoneRecordDTO> findRecordByPaymnetOrderIdAndStatus(Long orderId, String status);

    public List<PayphoneRecordDTO> bulkFindRecordByPaymnetOrderIdAndStatus(List<Long> orders, String status);

}
