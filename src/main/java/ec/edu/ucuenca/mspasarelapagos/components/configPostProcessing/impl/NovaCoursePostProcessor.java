package ec.edu.ucuenca.mspasarelapagos.components.configPostProcessing.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.components.configPostProcessing.PaymentConfigPostProcessor;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.OrderTransactionException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import ec.edu.ucuenca.mspasarelapagos.repository.BannerRecordRepository;
import ec.edu.ucuenca.mspasarelapagos.service.BannerService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.ECBannerResDto;
import ec.edu.ucuenca.util.exception.UCuencaException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.core.type.TypeReference;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.Date;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class NovaCoursePostProcessor implements PaymentConfigPostProcessor {

    private final BannerService bannerService;
    private final BannerRecordRepository bannerRecordRepository;
    private final ObjectMapper objectMapper;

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
            bannerRecord.setEnrollmentResponse(objectMapper.convertValue(bannerRes, new TypeReference<>() {}));

            if (!"Success".equals(bannerRes.getStatus())) {
                bannerRecord.setRequestStatus(HttpStatus.FAILED_DEPENDENCY.value());
                bannerRecordRepository.save(bannerRecord);
                log.info("BANNER ENROLLMENT FAIL RES: {}", objectMapper.writeValueAsString(bannerRes));
                throw new OrderTransactionException("NOVA_ENR_ERR", "ERROR, NOVA FEIGN ENROLLMENT FAILED",
                        "nova_registration", HttpStatus.FAILED_DEPENDENCY);
            }

            bannerRecord.setRequestStatus(HttpStatus.OK.value());
            bannerRecord.setBannerOrderNumber(new BigInteger(bannerRes.getPayOrder()));
            bannerRecordRepository.save(bannerRecord);

            log.info("BANNER ENROLLMENT RES: {}", objectMapper.writeValueAsString(bannerRes));
        } catch (FeignException e) {
            handleException(e, bannerRecord, "NOVA_COM_ERR");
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

        return null; // o construir y devolver un PaymentDto si se necesita
    }

    private void handleException(FeignException e, BannerRecordsEntity bannerRecord, String code) {
        bannerRecord.setRequestStatus(e.status());
        Map<String, Object> errorResponse;
        try {
            errorResponse = objectMapper.readValue(e.contentUTF8(), new TypeReference<>() {});
        } catch (Exception mappingException) {
            log.warn("Error mapping Feign response: {}", mappingException.getMessage());
            errorResponse = Map.of("error", e.contentUTF8());
        }

        bannerRecord.setEnrollmentResponse(errorResponse);
        bannerRecordRepository.save(bannerRecord);

        throw new OrderTransactionException(code, "ERROR, NOVA FEIGN ENROLLMENT FAILED",
                "nova_registration", HttpStatus.FAILED_DEPENDENCY);
    }
}

