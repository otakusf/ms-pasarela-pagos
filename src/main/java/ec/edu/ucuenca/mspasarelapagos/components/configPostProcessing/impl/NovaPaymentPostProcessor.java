package ec.edu.ucuenca.mspasarelapagos.components.configPostProcessing.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentMapper;
import ec.edu.ucuenca.mspasarelapagos.components.configPostProcessing.PaymentConfigPostProcessor;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.OrderTransactionException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.OriginDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PlataformPayDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.*;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseConfiguration;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaPaymentConfiguration;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.service.BannerFinancialTransactionService;
import ec.edu.ucuenca.mspasarelapagos.service.SendEmailService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.ComponentsBannerCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.ContinuingEducationCourse;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.NewPersonCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.NaturalPersonDetailDTO;
import ec.edu.ucuenca.util.exception.UCuencaException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class NovaPaymentPostProcessor implements PaymentConfigPostProcessor {

    private final BannerFinancialTransactionService bannerFinancialTransactionService;
    private final NewPersonCom personCom;
    private final SendEmailService sendEmailService;
    private final PaymentMapper paymentMapper;
    private final ComponentsBannerCom bannerCom;
    private final PaymentRepository paymentRepository;

    @Value("${intercomToken}")
    private String token;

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

        log.info("Processing the Nova Payment config:  PAYMENT ID - {}", paymentEntity.getIdPayment());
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

    @Override
    public PaymentDto changeStatusPayment(
            PaymentEntity paymentEntity,
            PaymentCouponEntity paymentCouponEntity,
            String payphoneTransactionId,
            BillDataEntity billData,
            DatosSession datosSession){
        log.info("Changing status for Nova Payment config: PAYMENT ID - {}", paymentEntity.getIdPayment());
        NaturalPersonDetailDTO personDetailDTO = personCom
                .searchNaturalPersonDetailByIdentification(paymentEntity.getIdentification(), token);

        OriginEntity origin = paymentEntity.getOrigin();
        try{
            BigDecimal amountDiscount = (paymentCouponEntity == null) ? BigDecimal.ZERO : paymentCouponEntity.getDiscountAmount();

            PaymentDto paymentDto = paymentMapper.entityTo(
                    updateCanceledPay(amountDiscount, paymentEntity, datosSession.recuperaUsuario(), payphoneTransactionId)
            );

            // Email al usuario
            sendEmailService.sendCompleteEmail(
                    personDetailDTO.getNames(),
                    List.of(billData.getEmail()),
                    paymentEntity.getPaymentStatus(),
                    paymentEntity.getTotalAmount(),
                    paymentEntity.getPaymentOrder().getPlataformPay().getName(),
                    paymentEntity.getProductName(),
                    paymentEntity.getIdPayment(),
                    paymentEntity.getIdentification(),
                    LocalDate.now(),
                    paymentEntity.getProductId()
            );
            return paymentDto;
        }  catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: {}", e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT", e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Method that update payment to canceled
     *
     * @param discountValue
     * @param paymentEntity
     * @param userUpdate
     * @param payphoneTransactionId
     * @return paymentEntity
     */
    public PaymentEntity updateCanceledPay(BigDecimal discountValue, PaymentEntity paymentEntity, String userUpdate,
                                           String payphoneTransactionId) {
        PaymentStatus paymentStatus = PaymentStatus.COMPLETED;
        paymentEntity.setTotalDiscountAmount(discountValue);

        // When a payment is in review, the discount from a coupon was already processed
        // so no need to add the discount again
        if (!paymentEntity.getPaymentStatus().equals(PaymentStatus.REVIEW))
            paymentEntity.setTotalAmount(paymentEntity.getTotalAmount().subtract(discountValue));
        paymentEntity.setPaymentStatus(paymentStatus);
        paymentEntity.setPaymentDate(LocalDateTime.now());
        paymentEntity.setPublicCode(payphoneTransactionId);
        paymentEntity.setFechaActualizacion(new Date());
        paymentEntity.setUsuarioActualizacion(userUpdate);
        return paymentRepository.save(paymentEntity);
    }
}

