package ec.edu.ucuenca.mspasarelapagos.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.comunication.PayphoneCom;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PayphoneConfirmationResDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PayphoneTransactionDTO;
import ec.edu.ucuenca.mspasarelapagos.service.PayphoneService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Class service to Payphone
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PayphoneServiceImpl implements PayphoneService {

    @Autowired
    private PayphoneCom payphoneCom;

    @Value("${payphoneToken}")
    private String payphoneToken;

    /**
     * Method to confirm a transaction to pay in payphone
     * 
     * @param transactionId       the ID of the transaction
     * @param clientTransactionId the client transaction ID
     * @param authToken           the authentication token
     * @return String the confirmation result
     */
    public PayphoneConfirmationResDTO confirmTransaction(PayphoneTransactionDTO payphoneTransaction) {

        String authHeader = "Bearer " + payphoneToken;

        PayphoneConfirmationResDTO confirmation = payphoneCom.confirmTransaction(authHeader, payphoneTransaction);

        if (!(confirmation.getStatusCode() == 3 || confirmation.getTransactionStatus().equals("Approved")))
            throw new PasarelaPagosException(
                    "ERROR, PAYMENT NOT APPROVED", HttpStatus.CONFLICT);

        return confirmation;
    }
}
