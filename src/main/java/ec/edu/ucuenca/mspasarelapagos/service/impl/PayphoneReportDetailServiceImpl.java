package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.io.Console;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentReportDetailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PayphoneRecordEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.mspasarelapagos.repository.BannerRecordRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PayphoneRecordRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentReportDetailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Class service to Payphone
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */

@RequiredArgsConstructor
@Slf4j
@Service
@Transactional
public class PayphoneReportDetailServiceImpl implements
        PaymentReportDetailService {

    private final PayphoneRecordRepository payphoneRecordRepository;
    private final BannerRecordRepository bannerRecordRepository;

    @Override
    public boolean supports(PlataformPayEntity platform) {
        return platform.getName().equals("PAYPHONE");
    }

    @Override
    public PaymentReportDetailDTO fetchDetails(PaymentOrderEntity order) {

        if (order.getPaymentOrderStatus() != PaymentOrderStatus.COMPLETED) {
            log.error("ERROR: payment with ID " + order.getIdPaymentOrder() + " is notcomplete yet");
        }

        // Status null will search for all status
        List<PayphoneRecordEntity> records = payphoneRecordRepository
                .findByPaymentOrderIdAndStatus(order.getIdPaymentOrder(), null);

        System.out.println("************ payphone detail before approved");
        System.out.println(records.get(0).getPayphoneRes());

        PayphoneRecordEntity entity = records.stream()
                .filter(record -> record.getPayphoneRes().get("transactionStatus").equals("Approved"))
                .collect(Collectors.toList()).get(0);

        System.out.println("Order Id: " + order.getIdPaymentOrder());
        BannerRecordsEntity bannerRecord = null;
        try {
            bannerRecord = bannerRecordRepository.findByOrderId(order.getIdPaymentOrder());
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Order Id good" + order.getIdPaymentOrder());

        String orderNumber = "No disponible";

        if (bannerRecord.getRequestStatus() == HttpStatus.OK.value()) {
            orderNumber = (String) bannerRecord.getEnrollmentResponse().get("payOrder");
        }

        if (bannerRecord.getRequestStatus() == HttpStatus.FAILED_DEPENDENCY.value())
            orderNumber = "No disponible - Error en matrícula";

        System.out.println("************ payphone detail");

        PaymentReportDetailDTO detail = PaymentReportDetailDTO.builder()
                .refNumber(entity.getIdPayphone().toString())
                .accountHolderName(entity.getPayphoneRes().get("optionalParameter4").toString())
                // With transfers we dont save the account holder document number
                .accountHolderDocumentNumber(entity.getPayphoneRes().get("document").toString())
                // Transfers have the same voucher and reference number
                .voucherNumber(entity.getPayphoneRes().get("recap").toString())
                .bannerOrderNumber(orderNumber)
                .build();

        return detail;

    }

}
