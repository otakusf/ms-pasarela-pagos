package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.Comparator;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.EnrollmentMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.OrderTransactionException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.EnrollmentBannerDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerCampusCode;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerMaritalStatusCode;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerNationCode;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerPayDetailCode;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BannerSexCode;
import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.EnrollmentProjection;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.EnrollmentStatusProjection;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseConfiguration;
import ec.edu.ucuenca.mspasarelapagos.repository.BannerRecordRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.service.BannerService;
import ec.edu.ucuenca.mspasarelapagos.service.BillDataService;
import ec.edu.ucuenca.mspasarelapagos.service.EventsService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.BannerCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.ComponentsBannerCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.AuxInfoCourseDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.ECBannerResDto;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.dinarp.DinarpClient;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.dinarp.dto.AcademicDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.NewPersonCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.LocationDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.NaturalPersonDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.PersonIdentificationDTO;
import ec.edu.ucuenca.util.exception.UCuencaException;
import feign.FeignException;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Class service for BannerIntegration
 * 
 * @author david.penafiel
 * @version 1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService, ApplicationContextAware {

    private final PaymentOrderRepository paymentOrderRepository;
    private final PaymentRepository paymentRepository;
    private final BannerRecordRepository bannerRecordRepository;
    private final BillDataService billDataService;
    private final NewPersonCom personCom;
    private final ComponentsBannerCom bannerCom;
    private final BannerCom bannerEthosCom;
    private final EnrollmentMapper enrollmentMapper;
    private final DinarpClient dinnarpCom;
    private final EventsService eventsService;
    private final EntityManager entityManager;
    private ApplicationContext applicationContext;

    // @Value("${continuingEducationTermCode}") private String
    // continuingEducationTermCode;

    // @Value("${nova.mode}")
    // private String paymentMode;

    @Value("${intercomToken}")
    private String token;

    @Value("${ethosToken}")
    private String ethosToken;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public ECBannerResDto retryEducationEnrollment(Long paymentOrderId)
            throws UCuencaException {
        List<BannerRecordsEntity> bannerRecordList = bannerRecordRepository.findByOrderId(paymentOrderId);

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

        if (bannerRecord == null) {
            throw new PasarelaPagosException("ERROR: RECORD IS NOT PRESENT", HttpStatus.CONFLICT);
        }

        ObjectMapper m = new ObjectMapper();
        try {

            ECBannerResDto bannerRes = continuingEducationEnrollment(paymentOrderId, bannerRecord);
            // return null;
            // Read again from database since bannerRecord ref will not be preserved by the
            // service
            bannerRecord = bannerRecordRepository.findById(bannerRecord.getId()).orElse(null);
            bannerRecord.setEnrollmentResponse(m.convertValue(bannerRes, new TypeReference<Map<String, Object>>() {
            }));

            // The request might have http ok status but failed anyway. I hate that
            if (!bannerRes.getStatus().equals("Success")) {
                bannerRecord.setRequestStatus(HttpStatus.FAILED_DEPENDENCY.value());
                bannerRecord = bannerRecordRepository.save(bannerRecord);

                log.info("BANNER ENROLLMENT FAIL RES: " + m.writeValueAsString(bannerRes));
                // FIXME: Again, this sill apply only for continuing and will have more than one
                // payment per order

                PaymentOrderEntity order = paymentOrderRepository.findById(paymentOrderId).orElse(null);
                eventsService.saveEvent(GatewayEventType.ENROLLENT_FAIL, order.getPayments().get(0));
                throw new OrderTransactionException("NOVA_ENR_ERR", "ERROR, NOVA FEIGN ENROLLMENT FAILED",
                        "nova_registration", HttpStatus.FAILED_DEPENDENCY);
            }

            // Otherwise the enrollment worked
            bannerRecord.setRequestStatus(HttpStatus.OK.value());
            bannerRecord.setBannerOrderNumber(new BigInteger(bannerRes.getPayOrder()));
            bannerRecord.setFechaActualizacion(new Date());
            bannerRecord.setUsuarioActualizacion(obtenerUsuarioSesion());
            bannerRecord = bannerRecordRepository.save(bannerRecord);

            log.info("BANNER ENROLLMENT RES: " + m.writeValueAsString(bannerRes));
            return bannerRes;
        } catch (FeignException e) {
            // We might have other type of errors, like internal server error from the api
            bannerRecord.setRequestStatus(e.status());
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

            bannerRecord.setEnrollmentResponse(errorResponse);
            bannerRecord = bannerRecordRepository.save(bannerRecord);

            log.info(e.toString());

            PaymentOrderEntity order = paymentOrderRepository.findById(paymentOrderId).orElse(null);
            eventsService.saveEvent(GatewayEventType.ENROLLENT_FAIL, order.getPayments().get(0));
            throw new PasarelaPagosException("ERROR, NOVA FEIGN ENROLLMENT FAILED", HttpStatus.FAILED_DEPENDENCY);
        } catch (JsonProcessingException e) {
            log.info(e.toString());
            throw new PasarelaPagosException("ERROR, UNEXPECTED ENROLLMENT FAILED", HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (UCuencaException e) {
            log.info(e.toString());
            throw new PasarelaPagosException("ERROR, UNEXPECTED ENROLLMENT FAILED", HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    @Override
    public ECBannerResDto continuingEducationEnrollment(Long paymentOrderId, BannerRecordsEntity record)
            throws UCuencaException {

        PaymentOrderEntity order = paymentOrderRepository.findById(paymentOrderId).orElse(null);

        if (order == null)
            throw new PasarelaPagosException("ORDER NOT FOUND", HttpStatus.NOT_FOUND);

        if (order.getPaymentOrderStatus() != PaymentOrderStatus.COMPLETED) {
            throw new PasarelaPagosException("ORDER NOT COMPLETED", HttpStatus.CONFLICT);
        }

        // Continuing education orders must have only one payment per order
        if (order.getPayments().size() != 1) {
            throw new PasarelaPagosException("MALFORMED ORDER", HttpStatus.CONFLICT);
        }

        // Building the object is kind of a pain in the ass, sorry for the ugly code
        //
        // try {
        // ObjectMapper m = new ObjectMapper();
        //
        PaymentEntity payment = order.getPayments().get(0);
        NovaCourseConfiguration novaConfig = (NovaCourseConfiguration) payment.getConfigs().get(0).getConfig();

        NaturalPersonDTO person = personCom.searchNaturalPersonByIdentification(order.getIdentification(),
                token);

        // System.out.println(m.writeValueAsString(person));

        // I.... I really hate this line
        // To put it simple we go through each identification looking for the main one
        PersonIdentificationDTO identificationDTO = person.getPerson().getPersonIdentifications().stream()
                .filter(identification -> identification.isMain()).collect(Collectors.toList()).get(0);

        // The city is the lowest location in the hierarchy
        LocationDTO city = person.getPerson().getAddressLocation();
        LocationDTO country = person.getPerson().getAddressLocation();

        // The country will be the highest parent
        while (country.getParent() != null) {
            country = country.getParent();
        }

        BillDataDto billData = billDataService.findByIdPaymentOrder(paymentOrderId);

        // Identification type for billData
        PersonIdentificationDTO billDataIdentificationType = personCom
                .searchIdentificationTypeById(billData.getIdentificationTypeId(), token);

        String discountDetail = "";
        String payDiscountAmount = "";

        if (payment.getTotalDiscountAmount() != BigDecimal.valueOf(0)) {
            discountDetail = BannerPayDetailCode.DWEC.getCode();
            payDiscountAmount = payment.getTotalDiscountAmount().toString();
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        String bannerToken = bannerEthosCom.getToken("Authorization " + ethosToken);
        String criteria = "%7Bperiodo%3A%22" + novaConfig.getTermCode() + "%22%2Cprograma%3A%22"
                + novaConfig.getProgramCode() + "%22%2Cnrc%3A%22" + payment.getProductId() + "%22%7D";

        List<AuxInfoCourseDTO> auxInfo = bannerEthosCom.getAuxCourseInfo(criteria, "bearer " + bannerToken,
                "application/vnd.hedtech.integration.v1.0.0+json", "application/json;charset=utf-8");
        String campusCode = BannerCampusCode.CEN.toString();
        if (auxInfo.size() > 0) {
            campusCode = auxInfo.get(0).getCodigoCampus();
        }

        String personAddress = "No Disponible";
        if (!person.getPerson().getMainAddressLine().isEmpty()) {
            personAddress = person.getPerson().getMainAddressLine().trim();
        }

        if (personAddress.length() > 70)
            personAddress = personAddress.substring(0, 70);

        String fullCellphone = person.getPerson().getCellphoneNumber() == null
                || person.getPerson().getCellphoneNumber().isEmpty() ? "0000000000"
                        : person.getPerson().getCellphoneNumber();

        // Phone regex
        String regex = "(\\+\\d+)\\s(.+)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(fullCellphone);
        String cellPhoneCountry = "";
        // Make sure that at most phones are 12 characters long
        String cellPhone = fullCellphone.replace("+", "");

        if (cellPhone.length() > 12) {
            cellPhone = cellPhone.substring(0, 12);
        }

        if (matcher.matches()) {
            cellPhoneCountry = matcher.group(1).replace("+", "");
            cellPhone = String.join("", matcher.group(2).split(" "));
            log.info("NEW NUMBER " + cellPhoneCountry + " " + cellPhone);
        }

        if (!matcher.matches() && fullCellphone.startsWith("+593")) {
            cellPhoneCountry = "593";
            cellPhone = fullCellphone.replaceFirst("^\\+593", "");
        }

        // Do the same check for bill phone
        String fullBillPhone = billData.getPhoneNumber();
        String billCellPhoneCountry = "";
        String billPhone = billData.getPhoneNumber().replace("+", "");

        if (billPhone.length() > 12) {
            billPhone = billPhone.substring(0, 12);
        }

        matcher = pattern.matcher(fullBillPhone);
        if (matcher.matches()) {
            billCellPhoneCountry = matcher.group(1).replace("+", "");
            billPhone = String.join("", matcher.group(2).split(" "));
            log.info("NEW NUMBER " + billCellPhoneCountry + " " + billPhone);
        }

        if (!matcher.matches() && fullBillPhone.startsWith("+593")) {
            billCellPhoneCountry = "593";
            billPhone = fullBillPhone.replaceFirst("^\\+593", "");
        }

        String sexCode;

        try {
            sexCode = BannerSexCode.fromDescription(person.getSex().getDescription()).getCode();
        } catch (IllegalArgumentException e) {
            AcademicDTO perData = dinnarpCom.getPersonDataById(identificationDTO.getIdentification());
            sexCode = BannerSexCode.fromDescription(perData.getDemograficos().get(0).getSexo()).getCode();
        }

        EnrollmentBannerDto enrollmentBannerDto = EnrollmentBannerDto.builder()
                .firstName(person.getFirstName())
                .middleName(person.getSecondName() != null && !person.getSecondName().isEmpty() ? person.getSecondName()
                        : ".")
                .firstLastName(person.getFirstLastName())
                .secondLastName(person.getSecondLastName() != null && !person.getSecondLastName().isEmpty()
                        ? person.getSecondLastName()
                        : ".")
                .persMainStreet(personAddress)
                // If the city and country have the same id, that means that we have only the
                // country
                .persAddressCity(city.getLocationId() == country.getLocationId() ? "No Disponible" : city.getName())
                .persAddressNation(BannerNationCode.fromCountry(country.getName()).getCode())
                .cellPhoneCountry(cellPhoneCountry)
                .cellPhoneNumber(cellPhone)
                .birthdate(person.getPerson().getBirthDate().format(formatter))
                .maritalStatusCode(
                        BannerMaritalStatusCode.fromDescription(person.getMaritalStatus().getDescription()).getCode())
                .sexCode(sexCode)
                .emailAddress(person.getPerson().getEmail().toLowerCase())
                .documentCode(identificationDTO.getCode())
                .documentNumber(identificationDTO.getIdentification())
                .tutorFirstLastName(billData.getLastName())
                .tutorSecondLastName("")
                .tutorFirstName(billData.getFirstName())
                .tutorMiddleName("")
                .tutorDocumentCode(billDataIdentificationType.getCode())
                .tutorDocumentNumber(billData.getIdentifierDocument())
                .tutorReltCode("H")
                .billPhoneCountry(billCellPhoneCountry)
                .billPhoneNumber(billPhone)
                .billMainStreet(billData.getAddress())
                .billAddressCity("CUENCA")
                .billAddressNation(BannerNationCode.EC.getCode())
                .billEmailAddress(billData.getEmail())
                // Yes, this is hardcoded for continuing education
                .admissionTypeCode("AG")
                .studentTypeCode("N")
                .residenceCode("L")
                .entryTermCode(novaConfig.getTermCode())
                .levelCode(novaConfig.getLvlCode())
                // .campusCode(BannerCampusCode.CEN.toString())
                .campusCode(campusCode)
                .program(novaConfig.getProgramCode())
                .crnCourse(payment.getProductId())
                // Rembeber that 1 is a transfer
                .payDetailCode(order.getPlataformPay().getIdPlataformPay() == 1 ? BannerPayDetailCode.PATB.getCode()
                        : BannerPayDetailCode.PAPH.getCode())
                .payAmount(order.getTotalAmount().toString())
                .payOrigin("Q")
                .payDiscountDetail(discountDetail)
                .payDiscountAmount(payDiscountAmount)
                .build();

        try {
            ObjectMapper m = new ObjectMapper();
            log.info("BANNER ENROLLMENT BODY FOR ORDER " + paymentOrderId + " "
                    + m.writeValueAsString(enrollmentBannerDto));
            record.setEnrollmentBannerDto(enrollmentBannerDto);
            bannerRecordRepository.save(record);

        } catch (JsonProcessingException e) {
            log.info("ERROR PARSING RECORD: " + e.toString());
            throw new PasarelaPagosException("ERROR, ENROLLMENT FAILED", HttpStatus.FAILED_DEPENDENCY);
        } catch (Exception e) {
            log.info("ERROR SAVING RECORD: " + e.toString());
            throw new PasarelaPagosException("ERROR, ENROLLMENT FAILED", HttpStatus.FAILED_DEPENDENCY);
        }

        return bannerCom.postContinuingEducationEnrollment(enrollmentMapper.modelToCom(enrollmentBannerDto));
    }

    @Override
    @Async
    public void backgroundRetryEducationEnrollment(List<Long> paymentIds) {
        // List<PaymentEntity> payments =
        // paymentRepository.findByIdPaymentIn(paymentIds);

        BannerService proxy = applicationContext.getBean(BannerService.class);

        for (var payment : paymentIds) {
            // try {
            // Each payment processed in its own transaction
            proxy.processSinglePaymentRetry(payment);
            log.info("Payment retried " + payment);
            // } catch (Exception e) {
            // log.error("Failed to process payment {}: {}", payment.getIdPayment(),
            // e.getMessage());
            // // Continue with other payments
            // }
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processSinglePaymentRetry(Long paymentId) {

        var payment = paymentRepository.findByIdPaymentIgnoreCurrent(paymentId);

        log.info("Processing payment retry: {}", payment.getIdPayment());
        try {
            var enrollmentEC = this.retryEducationEnrollment(payment.getPaymentOrder().getIdPaymentOrder());
            log.info("ENROLLMENT RETRY RES: {}", enrollmentEC.getStatus());

        } catch (Exception e) {
            log.error("Error in payment retry {}: {}", payment.getIdPayment(), e.toString());
        }
    }

    @Override
    public List<EnrollmentProjection> fetchEnrollmentSummary(List<String> filterIds) {

        if (filterIds != null && filterIds.isEmpty()) {
            filterIds = null;
        }

        LocalDateTime initDate = initEnrolDate != null
                ? initEnrolDate.atStartOfDay()
                : null;

        LocalDateTime endDate = endEnrolDate != null
                ? endEnrolDate.atTime(LocalTime.MAX)
                : null;

        System.out.println("Init date");
        System.out.println(initDate);
        System.out.println("End date");
        System.out.println(endDate);

        var payphoneSummary = bannerRecordRepository.findEnrollmentPayphoneDetails(filterIds, initDate, endDate);
        var transferSummary = bannerRecordRepository.findEnrollmentTransferDetails(filterIds, initDate, endDate);

        return Stream.of(payphoneSummary, transferSummary)
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }

    @Override
    public List<EnrollmentStatusProjection> fetchEnrollmentStatus(List<Long> filterIds) {

        if (filterIds != null && filterIds.isEmpty()) {
            filterIds = null;
        }

        var enrollmentSummary = bannerRecordRepository.findEnrollmentStatusDetailsByIds(filterIds);

        return enrollmentSummary;
    }

    /**
     * Método auxiliar para obtener el usuario de sesión.
     */
    private String obtenerUsuarioSesion() {
        try {
            DatosSession datosSession = new DatosSession();
            return datosSession.recuperaUsuario();
        } catch (Exception e) {
            log.error("Error al recuperar usuario de sesión: {}", e.getMessage(), e);
            throw new RuntimeException("Error al recuperar usuario de sesión", e);
        }
    }

    @Override
    public List<EnrollmentProjection> fetchEnrollmentSummary(List<String> filterIds) {

        if (filterIds != null && filterIds.isEmpty()) {
            filterIds = null;
        }

        var payphoneSummary = bannerRecordRepository.findEnrollmentPayphoneDetails(filterIds);
        var transferSummary = bannerRecordRepository.findEnrollmentTransferDetails(filterIds);

        return Stream.of(payphoneSummary, transferSummary)
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }

    @Override
    public List<EnrollmentStatusProjection> fetchEnrollmentStatus(List<Long> filterIds) {

        if (filterIds != null && filterIds.isEmpty()) {
            filterIds = null;
        }

        var enrollmentSummary = bannerRecordRepository.findEnrollmentStatusDetailsByIds(filterIds);

        return enrollmentSummary;
    }

    // public String getCurrentCountinuingEducationTerm() {
    // String currentYear = String.valueOf(LocalDate.now().getYear());
    //
    // return currentYear + continuingEducationTermCode;
    // }

}
