package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.io.Console;
import java.math.BigInteger;
import java.util.Date;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.comunication.PayphoneCom;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PayphoneConfirmationResDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PayphoneTransactionDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PayphoneRecordEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PayphoneRecordRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PayphoneService;
import feign.FeignException;
import io.swagger.v3.core.util.Json;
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

        String authHeader = "Bearer " + payphoneToken;
        ObjectMapper m = new ObjectMapper();
        PayphoneConfirmationResDTO confirmation;

        PaymentOrderEntity order = paymentOrderRepository.findById(payphoneTransaction.getOrderId()).orElse(null);

        if (order == null)
            throw new PasarelaPagosException(
                    "ERROR, ORDER NOT FOUND", HttpStatus.NOT_FOUND);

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
            throw new PasarelaPagosException("ERROR, ENROLLMENT FAILED", HttpStatus.FAILED_DEPENDENCY);
        } catch (Exception e) {
            System.out.println(e);
            throw e;
        }

        if (!(confirmation.getStatusCode() == 3 || confirmation.getTransactionStatus().equals("Approved")))
            throw new PasarelaPagosException(
                    "ERROR, PAYMENT NOT APPROVED", HttpStatus.CONFLICT);

        return confirmation;
    }
}
