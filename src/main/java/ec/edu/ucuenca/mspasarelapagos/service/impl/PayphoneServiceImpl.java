package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.lang.module.FindException;
import java.math.BigInteger;
import java.util.Date;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ec.edu.ucuenca.mspasarelapagos.config.exceptions.OrderTransactionException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PayphoneRecordEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PayphoneRecordRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PayphoneService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.payphone.PayphoneCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.payphone.dto.PayphoneConfirmationResDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.payphone.dto.PayphoneTransactionDTO;
import feign.FeignException;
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

    private final PayphoneRecordRepository payphoneRecordRepository;
    private final PaymentOrderRepository paymentOrderRepository;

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

        PaymentOrderEntity order = paymentOrderRepository.findByPublicCode(payphoneTransaction.getClientTxId())
                .orElseGet(() -> {
                    var confirmationList = payphoneRecordRepository.findOkByPayphoneId(payphoneTransaction.getId());

                    boolean duplicatePayphone = confirmationList.stream()
                            .anyMatch(curr -> !curr.getPaymentOrder().getIdPaymentOrder()
                                    .equals(payphoneTransaction.getOrderId()));

                    if (duplicatePayphone) {
                        throw new OrderTransactionException(
                                "PPH_TR_D",
                                "PAYPHONE DUPLICATION",
                                "payphone_check",
                                HttpStatus.CONFLICT);
                    }

                    return paymentOrderRepository.findById(payphoneTransaction.getOrderId()).orElse(null);
                });

        if (order == null) {
            throw new PasarelaPagosException("ERROR, ORDER NOT FOUND", HttpStatus.NOT_FOUND);
        }

        String authHeader = "Bearer " + payphoneToken;
        ObjectMapper m = new ObjectMapper();
        PayphoneConfirmationResDTO confirmation;

        PayphoneRecordEntity payphoneRecordEntity = PayphoneRecordEntity.builder()
                .idPayphone(BigInteger.valueOf(payphoneTransaction.getId()))
                .clientTxId(payphoneTransaction.getClientTxId())
                .paymentOrder(order)
                .build();
        payphoneRecordEntity.setFechaCreacion(new Date());
        payphoneRecordEntity.setUsuarioCreacion("usuarioSinAuditoria");
        payphoneRecordEntity = payphoneRecordRepository.save(payphoneRecordEntity);

        try {
            log.info("Confirming: " + m.writeValueAsString(payphoneTransaction));
        } catch (Exception e) {
            log.info("Error serializing payphone transaction");
        }

        try {
            confirmation = payphoneCom.confirmTransaction(authHeader, payphoneTransaction);
            payphoneRecordEntity.setPayphoneRes(m.convertValue(confirmation, new TypeReference<Map<String, Object>>() {
            }));
            payphoneRecordEntity = payphoneRecordRepository.save(payphoneRecordEntity);
        } catch (FeignException e) {

            // We might have other type of errors, like internal server error
            Map<String, Object> errorResponse;
            // All this mambo is to be able to save the response even if its not a json
            try {
                errorResponse = m.readValue(e.contentUTF8(),
                        new TypeReference<Map<String, Object>>() {
                        });
            } catch (Exception mappingException) {
                log.info(mappingException.toString());
                errorResponse = Map.of("error", e.contentUTF8());
            }

            payphoneRecordEntity.setPayphoneRes(errorResponse);
            payphoneRecordEntity = payphoneRecordRepository.save(payphoneRecordEntity);

            log.info(e.toString());

            if (e instanceof FeignException.NotFound)
                throw new OrderTransactionException("PPH_404_ERR", "Transaction not found", "payphone_check",
                        HttpStatus.NOT_FOUND);

            throw new OrderTransactionException("PPH_COM_ERR", "Error while communicating with payphone",
                    "payphone_check",
                    HttpStatus.FAILED_DEPENDENCY);
        } catch (Exception e) {
            log.info(e.toString());
            throw e;
        }

        // If the transaction is not approved throw an error
        if (!(confirmation.getStatusCode() == 3 || confirmation.getTransactionStatus().equals("Approved")))
            throw new OrderTransactionException("PPH_TR_N_A", "PAYMENT NOT APPROVED", "payphone_check",
                    HttpStatus.CONFLICT);

        return confirmation;
    }
}
