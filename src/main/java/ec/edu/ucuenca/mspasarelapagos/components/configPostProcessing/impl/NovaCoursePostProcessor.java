package ec.edu.ucuenca.mspasarelapagos.components.configPostProcessing.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentMapper;
import ec.edu.ucuenca.mspasarelapagos.components.configPostProcessing.PaymentConfigPostProcessor;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.OrderTransactionException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailConfigEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseConfiguration;
import ec.edu.ucuenca.mspasarelapagos.repository.BannerRecordRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.SubOriginEmailConfigRepository;
import ec.edu.ucuenca.mspasarelapagos.service.BannerService;
import ec.edu.ucuenca.mspasarelapagos.service.EventsService;
import ec.edu.ucuenca.mspasarelapagos.service.ProductVirtualKeyService;
import ec.edu.ucuenca.mspasarelapagos.service.SendEmailService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.ComponentsBannerCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.ContinuingEducationCourse;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.ECBannerResDto;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.NewPersonCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.NaturalPersonDetailDTO;
import ec.edu.ucuenca.util.exception.UCuencaException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.core.type.TypeReference;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class NovaCoursePostProcessor implements PaymentConfigPostProcessor {

    private final BannerService bannerService;
    private final BannerRecordRepository bannerRecordRepository;
    private final ObjectMapper objectMapper;
    private final NewPersonCom personCom;
    private final PaymentMapper paymentMapper;
    private final ProductVirtualKeyService productVirtualKeyService;
    private final SendEmailService sendEmailService;
    private final ComponentsBannerCom bannerCom;
    private final SubOriginEmailConfigRepository subOriginEmailConfigRepository;
    private final PaymentRepository paymentRepository;
    private final EventsService eventsService;

    @Value("${intercomToken}")
    private String token;

    @Override
    public PaymentConfigurationEnum getConfigType() {
        return PaymentConfigurationEnum.NOVA_COURSE;
    }

    @Override
    public PaymentDto process(
            PaymentEntity paymentEntity,
            PaymentCouponEntity paymentCouponEntity,
            String payphoneTransactionId,
            BillDataEntity billData,
            DatosSession datosSession) throws UCuencaException {

        log.info("Processing the Nova Course config:  PAYMENT ID - {}", paymentEntity.getIdPayment());
        BannerRecordsEntity bannerRecord = BannerRecordsEntity.builder()
                .billData(billData)
                .billDate(LocalDate.now())
                .build();

        bannerRecord.setFechaCreacion(new Date());
        bannerRecord.setUsuarioCreacion(datosSession.recuperaUsuario());
        bannerRecord = bannerRecordRepository.save(bannerRecord);

        try {
            ECBannerResDto bannerRes = bannerService
                    .continuingEducationEnrollment(paymentEntity.getPaymentOrder().getIdPaymentOrder(), bannerRecord);

            bannerRecord = bannerRecordRepository.findById(bannerRecord.getId()).orElse(null);
            bannerRecord.setEnrollmentResponse(objectMapper.convertValue(bannerRes, new TypeReference<>() {
            }));

            if (!"Success".equals(bannerRes.getStatus())) {
                bannerRecord.setRequestStatus(HttpStatus.FAILED_DEPENDENCY.value());
                bannerRecordRepository.save(bannerRecord);
                log.info("BANNER ENROLLMENT FAIL RES: {}", objectMapper.writeValueAsString(bannerRes));
                eventsService.saveEvent(GatewayEventType.ENROLLENT_FAIL, paymentEntity);

                throw new OrderTransactionException("NOVA_ENR_ERR", "ERROR, NOVA FEIGN ENROLLMENT FAILED",
                        "nova_registration", HttpStatus.FAILED_DEPENDENCY);
            }

            bannerRecord.setRequestStatus(HttpStatus.OK.value());
            bannerRecord.setBannerOrderNumber(new BigInteger(bannerRes.getPayOrder()));
            bannerRecordRepository.save(bannerRecord);

            log.info("BANNER ENROLLMENT RES: {}", objectMapper.writeValueAsString(bannerRes));
        } catch (FeignException e) {
            handleException(e, bannerRecord, "NOVA_COM_ERR");
            eventsService.saveEvent(GatewayEventType.ENROLLENT_FAIL, paymentEntity);
        } catch (JsonProcessingException e) {
            log.error("NOVA_JSON_ERR - {}", e.getMessage());
            throw new OrderTransactionException("NOVA_JSON_ERR", "ERROR, UNEXPECTED ENROLLMENT ERROR",
                    "nova_registration", HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (UCuencaException e) {
            log.error("UC_ERR - {}", e.getMessage());
            throw new OrderTransactionException("UC_ERR", "ERROR, UNEXPECTED UCUENCA ERROR",
                    "nova_registration", HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            log.error("UNX_ERR - {}", e.getMessage());
            throw new OrderTransactionException("UNX_ERR", "ERROR, UNEXPECTED ERROR",
                    "nova_registration", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return null;
    }

    private void handleException(FeignException e, BannerRecordsEntity bannerRecord, String code) {
        bannerRecord.setRequestStatus(e.status());
        Map<String, Object> errorResponse;
        try {
            errorResponse = objectMapper.readValue(e.contentUTF8(), new TypeReference<>() {
            });
        } catch (Exception mappingException) {
            log.warn("Error mapping Feign response: {}", mappingException.getMessage());
            errorResponse = Map.of("error", e.contentUTF8());
        }

        bannerRecord.setEnrollmentResponse(errorResponse);
        bannerRecordRepository.save(bannerRecord);

        throw new OrderTransactionException(code, "ERROR, NOVA FEIGN ENROLLMENT FAILED",
                "nova_registration", HttpStatus.FAILED_DEPENDENCY);
    }

    @Override
    public PaymentDto changeStatusPayment(
            PaymentEntity paymentEntity,
            PaymentCouponEntity paymentCouponEntity,
            String payphoneTransactionId,
            BillDataEntity billData,
            DatosSession datosSession) {

        log.info("Changing status for NovaCourse Configuration — Payment ID: {}", paymentEntity.getIdPayment());

        NaturalPersonDetailDTO personDetailDTO = personCom
                .searchNaturalPersonDetailByIdentification(paymentEntity.getIdentification(), token);

        OriginEntity origin = paymentEntity.getOrigin();

        try {
            BigDecimal amountDiscount = (paymentCouponEntity == null) ? BigDecimal.ZERO
                    : paymentCouponEntity.getDiscountAmount();

            PaymentDto paymentDto = paymentMapper.entityTo(
                    updateCanceledPay(amountDiscount, paymentEntity, datosSession.recuperaUsuario(),
                            payphoneTransactionId));

            // NovaCourseConfiguration config = (NovaCourseConfiguration)
            // paymentEntity.getConfigs().get(0).getConfig();
            NovaCourseConfiguration config = (NovaCourseConfiguration) paymentEntity.getConfigs().iterator().next()
                    .getConfig();

            ContinuingEducationCourse courseOfferDTO = ((ArrayList<ContinuingEducationCourse>) bannerCom
                    .getCourseByCRN(config.getTermCode(), paymentDto.getProductId())).get(0);

            // Email al usuario
            sendEmailService.sendCompleteEmail(
                    personDetailDTO.getNames(),
                    List.of(billData.getEmail()),
                    paymentEntity.getPaymentStatus(),
                    paymentEntity.getTotalAmount(),
                    paymentEntity.getPaymentOrder().getPlataformPay().getName(),
                    courseOfferDTO.getCrseTitle(),
                    paymentEntity.getIdPayment(),
                    paymentEntity.getIdentification(),
                    LocalDate.now(),
                    courseOfferDTO.getCrn().toString());

            Map<String, Object> keyBody = Map.of(
                    "configType", config.getConfigType(),
                    "crn", paymentEntity.getProductId(),
                    "lvlCode", config.getLvlCode(),
                    "termCode", config.getTermCode(),
                    "programCode", config.getProgramCode());

            ProductVirtualKeyEntity virtualKey = productVirtualKeyService.getVirtualKey(origin.getIdOrigin(), keyBody);

            if (virtualKey == null) {
                // Email a origin
                sendEmailService.sendEmailSuppliers(List.of(origin.getEmail()),
                        paymentEntity.getPaymentStatus(),
                        paymentEntity.getTotalAmount(),
                        origin.getPersonInCharge(),
                        paymentEntity.getPaymentOrder().getPlataformPay().getName(),
                        courseOfferDTO.getCrseTitle(),
                        paymentEntity.getIdPayment(),
                        paymentEntity.getIdentification(),
                        LocalDate.now(),
                        courseOfferDTO.getCrn().toString());
                return paymentDto;
            }

            List<SubOriginEmailConfigEntity> emailConfigs = subOriginEmailConfigRepository
                    .findByVirtualKeyId(virtualKey.getIdProductKey());

            if (emailConfigs.isEmpty()) {
                sendEmailService.sendEmailSuppliers(List.of(origin.getEmail()),
                        paymentEntity.getPaymentStatus(),
                        paymentEntity.getTotalAmount(),
                        origin.getPersonInCharge(),
                        paymentEntity.getPaymentOrder().getPlataformPay().getName(),
                        courseOfferDTO.getCrseTitle(),
                        paymentEntity.getIdPayment(),
                        paymentEntity.getIdentification(),
                        LocalDate.now(),
                        courseOfferDTO.getCrn().toString());
                return paymentDto;
            }

            for (var emailConfig : emailConfigs) {
                SubOriginEntity subOrigin = emailConfig.getSubOrigin();
                List<String> emails = subOrigin.getEmails().stream()
                        .map(SubOriginEmailEntity::getEmail)
                        .toList();

                sendEmailService.sendEmailSuppliers(emails,
                        paymentEntity.getPaymentStatus(),
                        paymentEntity.getTotalAmount(),
                        subOrigin.getName(),
                        paymentEntity.getPaymentOrder().getPlataformPay().getName(),
                        courseOfferDTO.getCrseTitle(),
                        paymentEntity.getIdPayment(),
                        paymentEntity.getIdentification(),
                        LocalDate.now(),
                        courseOfferDTO.getCrn().toString());
            }

            return paymentDto;

        } catch (MapperException e) {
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
