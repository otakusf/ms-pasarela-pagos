package ec.edu.ucuenca.mspasarelapagos.components.configPostProcessing.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.components.configPostProcessing.PaymentConfigPostProcessor;
import ec.edu.ucuenca.mspasarelapagos.model.dto.OriginDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PlataformPayDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerFinancialTransaction;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.service.BannerFinancialTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@RequiredArgsConstructor
public class NovaPaymentPostProcessor implements PaymentConfigPostProcessor {

    private final BannerFinancialTransactionService bannerFinancialTransactionService;

    @Override
    public PaymentConfigurationEnum getConfigType() {
        return PaymentConfigurationEnum.NOVA_PAYMENT;
    }

    @Override
    public PaymentDto process(
            PaymentEntity paymentEntity,
            PaymentCouponEntity paymentCouponEntity,
            String payphoneTransactionId,
            BillDataEntity billData,
            DatosSession datosSession) {

        String[] parts = paymentEntity.getProductId().split("-");
        String transferNumber = parts.length > 1 ? parts[1] : null;

        if (transferNumber == null) {
            throw new IllegalArgumentException("No se pudo obtener transferNumber del productId: " + paymentEntity.getProductId());
        }

        // Pagar la deuda en Banner usando el transferNumber
        BannerFinancialTransaction paymentTransaction =
                bannerFinancialTransactionService.payDebtByTransferNumber(Long.valueOf(transferNumber));

        // Construir el PaymentDto completando los campos obligatorios
        return PaymentDto.builder()
                .idPayment(paymentEntity.getIdPayment())
                .publicCode(paymentEntity.getPublicCode())
                .idPerson(String.valueOf(paymentEntity.getIdPerson()))
                .identification(paymentEntity.getIdentification())
                .paymentStatus(PaymentStatus.COMPLETED)
                .plataformPay(
                        PlataformPayDto.builder()
                                .idPlataformPay(paymentEntity.getPaymentOrder().getPlataformPay().getIdPlataformPay())
                                .name(paymentEntity.getPaymentOrder().getPlataformPay().getName())
                                .description(paymentEntity.getPaymentOrder().getPlataformPay().getDescription())
                                .build()
                )
                .origin(
                        OriginDto.builder()
                                .idOrigin(paymentEntity.getOrigin().getIdOrigin())
                                .name(paymentEntity.getOrigin().getName())
                                .email(paymentEntity.getOrigin().getEmail())
                                .applicationId(paymentEntity.getOrigin().getApplicationId())
                                .personInCharge(paymentEntity.getOrigin().getPersonInCharge())
                                .build()
                )
                .productId(paymentEntity.getProductId())
                .productName(paymentEntity.getProductName())
                .originalAmount(paymentEntity.getOriginalAmount())
                .totalDiscountAmount(paymentEntity.getTotalDiscountAmount())
                .totalAmount(paymentEntity.getTotalAmount())
                .vigent(paymentEntity.getVigent())
                .observation("Pago completado - Recibo: " + paymentTransaction.getReceiptNumber())
                .fechaCreacion(new Date())
                .build();
    }
}

