package ec.edu.ucuenca.mspasarelapagos.service;
/**
 * Class service to Payphone
 * @author jonnathan.valdez
 * @version 1.0
 */
public interface PayphoneService {
    /**
     * Method to confirm a transaction to pay in payphone
     * @param transactionId the ID of the transaction
     * @param clientTransactionId the client transaction ID
     * @param authToken the authentication token
     * @return String the confirmation result
     */
    public String confirmTransaction(int transactionId, String clientTransactionId, String authToken);
}
