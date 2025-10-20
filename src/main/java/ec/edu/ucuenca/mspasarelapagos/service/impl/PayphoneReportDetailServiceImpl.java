package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.io.Console;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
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

        PayphoneRecordEntity entity = records.stream()
                .filter(record -> record.getPayphoneRes().get("transactionStatus").equals("Approved"))
                .collect(Collectors.toList()).get(0);

        BannerRecordsEntity bannerRecord = null;
        try {

            List<BannerRecordsEntity> recordList = bannerRecordRepository.findByOrderId(order.getIdPaymentOrder());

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

        Object accountHolder = entity.getPayphoneRes().get("optionalParameter4");

        PaymentReportDetailDTO detail = PaymentReportDetailDTO.builder()
                .orderId(entity.getPaymentOrder().getIdPaymentOrder())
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

    public List<PaymentReportDetailDTO> batchFetchDetails(List<PaymentOrderEntity> orders) {

        boolean anyIncomplete = orders.stream()
                .anyMatch((order) -> order.getPaymentOrderStatus() != PaymentOrderStatus.COMPLETED);
        if (anyIncomplete) {
            log.error("ERROR: not all orders are complete");
        }

        var orderIds = orders.stream().map(PaymentOrderEntity::getIdPaymentOrder).toList();

        // Status null will search for all status
        List<PayphoneRecordEntity> payphoneRecords = payphoneRecordRepository
                .findListByPaymentOrderIdAndStatus(orderIds, null);

        if (payphoneRecords.isEmpty())
            return List.of();

        // The disctinc was causing some trouble so I end up filtering this in the
        // server, not the best but I prefer that over N+1 queries
        List<BannerRecordsEntity> bannerRecords = bannerRecordRepository.findBatchByOrderId(orderIds);
        Map<Long, BannerRecordsEntity> bannerMap = bannerRecords.stream()
                .collect(Collectors.toMap(
                        record -> record.getBillData().getPaymentOrder().getIdPaymentOrder(),
                        Function.identity(),
                        (existing, replacement) -> existing // Keep first (newest due to ORDER BY DESC)
                ));

        List<PaymentReportDetailDTO> detailList = new ArrayList<>();

        for (PayphoneRecordEntity payphoneRecord : payphoneRecords) {

            BannerRecordsEntity bannerRecord = bannerMap.get(payphoneRecord.getPaymentOrder().getIdPaymentOrder());
            String orderNumber = "No disponible";

            if (bannerRecord.getRequestStatus() == HttpStatus.OK.value()) {
                orderNumber = (String) bannerRecord.getEnrollmentResponse().get("payOrder");
            }

            if (bannerRecord.getRequestStatus() == HttpStatus.FAILED_DEPENDENCY.value())
                orderNumber = "No disponible - Error en matrícula";

            Object accountHolder = payphoneRecord.getPayphoneRes().get("optionalParameter4");

            PaymentReportDetailDTO detail = PaymentReportDetailDTO.builder()
                    .orderId(payphoneRecord.getPaymentOrder().getIdPaymentOrder())
                    .refNumber(payphoneRecord.getIdPayphone().toString())
                    .accountHolderName(accountHolder != null ? accountHolder.toString() : "")
                    // With transfers we dont save the account holder document number
                    .accountHolderDocumentNumber(payphoneRecord.getPayphoneRes().get("document").toString())
                    // Transfers have the same voucher and reference number
                    .voucherNumber(payphoneRecord.getPayphoneRes().get("recap").toString())
                    .bannerOrderNumber(orderNumber)
                    .build();

            detailList.add(detail);
        }

        return detailList;
    }

}
