package ec.edu.ucuenca.mspasarelapagos.service;

public interface PayphoneService {
    public String confirmTransaction(int transactionId, String clientTransactionId, String authToken);
}
