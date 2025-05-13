package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.List;
import java.util.Comparator;
import java.util.Date;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentReportDetailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransferEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.BannerRecordRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentTransferRepository;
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
public class TransferReportDetailServiceImpl implements PaymentReportDetailService {

    private final PaymentTransferRepository paymentTransferRepository;
    private final BannerRecordRepository bannerRecordRepository;

    @Override
    public boolean supports(PlataformPayEntity platform) {
        return platform.getName().equals("TRANSFERENCIA");
    }

    @Override
    public PaymentReportDetailDTO fetchDetails(PaymentOrderEntity paymentOrderEntity) {

        PaymentTransferEntity entity = this.paymentTransferRepository.findByPaymentOrder(paymentOrderEntity)
                .orElse(null);

        if (entity == null)
            return null;

        List<BannerRecordsEntity> bannerRecordList = bannerRecordRepository
                .findByOrderId(paymentOrderEntity.getIdPaymentOrder());
        bannerRecordList.sort(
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
                });
        BannerRecordsEntity bannerRecord = bannerRecordList.get(0);

        String orderNumber = "No disponible";

        if (bannerRecord.getRequestStatus() == HttpStatus.OK.value()) {
            orderNumber = (String) bannerRecord.getEnrollmentResponse().get("payOrder");
        }

        if (bannerRecord.getRequestStatus() == HttpStatus.FAILED_DEPENDENCY.value())
            orderNumber = "No disponible - Error en matrícula";

        System.out.println("************ transfer detail");

        PaymentReportDetailDTO detail = PaymentReportDetailDTO.builder()
                .refNumber(entity.getReferenceNumber())
                .accountHolderName(entity.getAccountHolder())
                // With transfers we dont save the account holder document number
                .accountHolderDocumentNumber("")
                // Transfers have the same voucher and reference number
                .voucherNumber(entity.getReferenceNumber())
                .bannerOrderNumber(orderNumber)
                .build();

        return detail;
    }

}
