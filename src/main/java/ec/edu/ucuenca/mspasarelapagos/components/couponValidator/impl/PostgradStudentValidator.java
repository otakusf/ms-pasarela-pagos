package ec.edu.ucuenca.mspasarelapagos.components.couponValidator.impl;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import ec.edu.ucuenca.mspasarelapagos.components.couponValidator.CouponValidator;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.StudentRegistrationEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerCampusCode;
import ec.edu.ucuenca.mspasarelapagos.repository.StudentRegistrationRepository;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.BannerCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.InformacionAcademicaEstudianteBanner;
import feign.FeignException.FeignClientException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class PostgradStudentValidator implements CouponValidator {

    private final StudentRegistrationRepository studentRegistrationRepository;
    private final BannerCom bannerCom;

    @Value("${ethosToken}")
    private String ethosToken;

    @Override
    public Long getTypeId() {
        // ID 2 is for alumni coupons
        return 7L;
    } // each implementation identifies its type

    @Override
    public boolean validate(CouponEntity coupon, PaymentEntity payment) {

        log.info(
                "VALIDATING GRAD STUDENT COUPON: " + coupon.getCode() + " " + "PAYMENT ID - " + payment.getIdPayment());

        StudentRegistrationEntity registration = studentRegistrationRepository
                .findByCardnumber(payment.getIdentification()).orElse(null);

        if (registration == null) {
            log.error("ERROR, ENROLLMENT NOT FOUND, NOT A STUDENT");
            throw new PasarelaPagosException("ERROR, ENROLLMENT NOT FOUND, NOT A STUDENT",
                    HttpStatus.FORBIDDEN);
        }

        String token = bannerCom.getToken("Authorization " + ethosToken);

        Map<String, Object> criteriaMap = new HashMap<>();

        criteriaMap.put("banner_id", registration.getUserid());

        ObjectMapper mapper = new ObjectMapper();
        String jsonString = "";
        try {
            jsonString = mapper.writeValueAsString(criteriaMap);
        } catch (Exception e) {
        }

        // URI encode the JSON string
        String encoded = URLEncoder.encode(jsonString, StandardCharsets.UTF_8);

        List<InformacionAcademicaEstudianteBanner> enrrollInfo = new ArrayList<>();
        try {
            enrrollInfo = bannerCom.getInformacionAcademica(encoded, "bearer " + token,
                    "application/vnd.hedtech.integration.v1.0.0+json",
                    "application/json;charset=utf-8");
        } catch (FeignClientException ex) {

        }

        if (enrrollInfo.size() == 0) {
            log.error("ERROR, COULD FIND NOVA ACADEMIC INFO");
            throw new PasarelaPagosException("ERROR, COULD FIND NOVA ACADEMIC INFO",
                    HttpStatus.FORBIDDEN);
        }

        List<InformacionAcademicaEstudianteBanner> filteredList = enrrollInfo.stream()
                .filter(info -> {
                    String codPerEfec = info.getCodPerEfec();
                    if (codPerEfec == null || codPerEfec.length() < 2)
                        return false;
                    try {
                        int lastTwoDigits = Integer.parseInt(codPerEfec.substring(codPerEfec.length() - 2));
                        return lastTwoDigits >= 60 && lastTwoDigits <= 79;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                })
                .collect(Collectors.toList());

        if (filteredList.size() == 0) {
            log.error("ERROR, NO VALID ACADEMIC DATA FOUND");
            throw new PasarelaPagosException("ERROR, NO VALID ACADEMIC DATA FOUND",
                    HttpStatus.FORBIDDEN);
        }

        filteredList.sort(Comparator.comparing(
                InformacionAcademicaEstudianteBanner::getCodPerEfec,
                Comparator.nullsLast(Comparator.reverseOrder())));

        String latestTerm = enrrollInfo.get(0).getCodPerEfec();
        int lastCode = Integer.parseInt(latestTerm.substring(latestTerm.length() - 2));

        return lastCode >= 70 && lastCode < 80;

    }
}
