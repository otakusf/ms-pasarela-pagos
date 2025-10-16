package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.io.Console;
import java.util.Comparator;
import java.util.Date;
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

        if (records.size() == 0) {
            return PaymentReportDetailDTO.builder()
                    .refNumber("--")
                    .accountHolderName("--")
                    // With transfers we dont save the account holder document number
                    .accountHolderDocumentNumber("--")
                    // Transfers have the same voucher and reference number
                    .voucherNumber("--")
                    .bannerOrderNumber("--")
                    .build();
        }

        System.out.println("Order ID " + order.getIdPaymentOrder());
        System.out.println("************ payphone detail before approved");

        System.out.println(records.get(0).getPayphoneRes());
        System.out.println("************ payphone detail before approved _2");

        PayphoneRecordEntity entity = records.stream()
                .filter(record -> record.getPayphoneRes().get("transactionStatus").equals("Approved"))
                .collect(Collectors.toList()).get(0);

        System.out.println("Order Id: " + order.getIdPaymentOrder());
        BannerRecordsEntity bannerRecord = null;
        try {

            List<BannerRecordsEntity> recordList = bannerRecordRepository.findByOrderId(order.getIdPaymentOrder());
            ;
            recordList.sort(
                    new Comparator<BannerRecordsEntity>() {
                        @Override
                        public int compare(BannerRecordsEntity e1, BannerRecordsEntity e2) {
                            Date e1Date = e1.getFechaActualizacion() != null ? e1.getFechaActualizacion()
                                    : e1.getFechaCreacion();

                            Date e2Date = e2.getFechaActualizacion() != null ? e2.getFechaActualizacion()
                                    : e2.getFechaCreacion();
                            // For newest first, compare e2 to e1
                            return e2Date.compareTo(e1Date);
                        }
                    }

            );
            // Use the newest redcord
            bannerRecord = recordList.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.toString());
        }

        String orderNumber = "No disponible";

        if (bannerRecord.getRequestStatus() == HttpStatus.OK.value()) {
            orderNumber = (String) bannerRecord.getEnrollmentResponse().get("payOrder");
        }

        if (bannerRecord.getRequestStatus() == HttpStatus.FAILED_DEPENDENCY.value())
            orderNumber = "No disponible - Error en matrícula";

        System.out.println("************ payphone detail");

        Object accountHolder = entity.getPayphoneRes().get("optionalParameter4");

        PaymentReportDetailDTO detail = PaymentReportDetailDTO.builder()
                .refNumber(entity.getIdPayphone().toString())
                .accountHolderName(accountHolder != null ? accountHolder.toString() : "")
                // With transfers we dont save the account holder document number
                .accountHolderDocumentNumber(entity.getPayphoneRes().get("document").toString())
                // Transfers have the same voucher and reference number
                .voucherNumber(entity.getPayphoneRes().get("recap").toString())
                .bannerOrderNumber(orderNumber)
                .build();

        return detail;

    }

}
