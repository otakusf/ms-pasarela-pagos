package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.PayphoneRecordMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PayphoneRecordDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PayphoneRecordEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PayphoneRecordRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PayphoneRecordService;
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
@Slf4j
@Transactional
@RequiredArgsConstructor
public class PayphoneRecordServiceImpl implements PayphoneRecordService {

    private final PayphoneRecordRepository payphoneRecordRepository;
    private final PayphoneRecordMapper paymentTransferMapper;

    /**
     * Method to confirm a transaction to pay in payphone
     * 
     * @param transactionId       the ID of the transaction
     * @param clientTransactionId the client transaction ID
     * @param authToken           the authentication token
     * @return String the confirmation result
     */
    @Override
    public List<PayphoneRecordDTO> findRecordByPaymnetOrderIdAndStatus(Long orderId, String status) {

        if (status != null && !(status.equals("Canceled") || status.equals("Approved") || status.isEmpty())) {
            log.error("ERROR: INVALID PAYPHONE STATUS");
            throw new PasarelaPagosException(
                    "ERROR: ONLY \'Approved\' OR \'Canceled\' STATUS ARE VALID",
                    HttpStatus.BAD_REQUEST);
        }
        List<PayphoneRecordEntity> entities;

        entities = payphoneRecordRepository.findByPaymentOrderIdAndStatus(orderId, status);

        if (entities.size() == 0) {
            log.error("ERROR: No Payphone records for order " + orderId + " with status " + status);
            throw new PasarelaPagosException(
                    "ERROR: No records found",
                    HttpStatus.NOT_FOUND);
        }

        List<PayphoneRecordDTO> dtoRecords = entities.stream().map(paymentTransferMapper::entityTo)
                .collect(Collectors.toList());

        return dtoRecords;
    }
}
