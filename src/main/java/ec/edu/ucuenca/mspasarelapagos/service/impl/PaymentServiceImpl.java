package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentConfigMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentDataInformationMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCompleteDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDataInformationDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentConfigEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailConfigEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseConfiguration;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaPaymentConfiguration;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.PaymentConfiguration;
import ec.edu.ucuenca.mspasarelapagos.repository.BillDataRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentConfigRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentCouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.SubOriginEmailConfigRepository;
import ec.edu.ucuenca.mspasarelapagos.service.FinancialTransactionService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import ec.edu.ucuenca.mspasarelapagos.service.ProductVirtualKeyService;
import ec.edu.ucuenca.mspasarelapagos.service.SendEmailService;
import ec.edu.ucuenca.mspasarelapagos.service.SubOriginService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.ComponentsBannerCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.ContinuingEducationCourse;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.NewPersonCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.NaturalPersonDetailDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Class service implement for payment
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@RequiredArgsConstructor
@Slf4j
@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    @Value("${administratorEmail}")
    private String administratorEmail;
    private final PaymentRepository paymentRepository;
    private final OriginRepository originRepository;
    private final PaymentCouponRepository paymentCouponRepository;
    private final CouponCourseRepository couponCourseRepository;
    private final BillDataRepository billDataRepository;
    private final PaymentMapper paymentMapper;
    private final NewPersonCom personCom;
    private final SendEmailService sendEmailService;
    private final PaymentDataInformationMapper paymentDataInformationMapper;
    private final PaymentConfigMapper paymentConfigMapper;
    private final PaymentOrderRepository paymentOrderRepository;
    private final PaymentConfigRepository paymentConfigRepository;
    private final SubOriginEmailConfigRepository subOriginEmailConfigRepository;
    private final ComponentsBannerCom bannerCom;
    private final FinancialTransactionService financialTransactionService;
    private final SendEmailService sendEmailService;
    private final SubOriginService subOriginService;
    private final ProductVirtualKeyService productVirtualKeyService;
    private final ConfigurationBannerPaymentOrdersService configurationBannerPaymentOrdersService;

    private final BannerFinancialTransactionService bannerFinancialTransactionService;
    // private final BannerService bannerService;
    @Value("${intercomToken}")
    private String token;

    /**
     * Method that create a new pending payment for first time
     * 
     * @param paymentCreate
     * @return paymentDto
     */
    @Override
    public PaymentDto createPendingPayment(PaymentCreateDto paymentCreate) {
        try {
            DatosSession datosSession = new DatosSession();
            PaymentStatus paymentStatus = PaymentStatus.PENDING;
            OriginEntity originEntity = originReturn(paymentCreate.getOriginId());
            BigDecimal originalAmount = paymentCreate.getOriginalAmount();
            BigDecimal zero = BigDecimal.valueOf(0);
            LocalDateTime now = LocalDate.now().atStartOfDay();
            PaymentDto paymentNew;
            String identification = paymentCreate.getIdentification();
            NaturalPersonDetailDTO person = personCom.searchNaturalPersonDetailByIdentification(identification,
                    token);
            int hourVigent = paymentCreate.getHourVigent();
            try {

                // Creating a new payment is not that smooth with a mapper, so manual it is
                PaymentEntity paymentEntity = setPaymentNew(identification, person.getPersonId(), paymentStatus,
                        originEntity, originalAmount, zero, originalAmount, now.plusHours(hourVigent),
                        datosSession.recuperaUsuario(), paymentCreate.getProductId(), paymentCreate.getProductName());

                // By default all payments take payphone as platform
                // Dont forget that id=2 is for payphone, the L is just to make it a long :v
                // UPDATE 09/01/2025: Rouse said no default v:
                // PlataformPayEntity payphoneEntity =
                // plataformPayRepository.findByIdPlataformPay(2L);
                // paymentEntity.setPlataformPay(payphoneEntity);

                paymentEntity = paymentRepository.save(
                        paymentEntity);

                PaymentConfiguration paymentConfig = paymentConfigMapper.toConfig(paymentCreate.getConfig());

                // System.out.println(paymentConfig instanceof NovaCourseConfiguration);

                PaymentConfigEntity configEntity = PaymentConfigEntity.builder().payment(paymentEntity)
                        .configType(paymentConfig.getConfigType().toString())
                        .config(paymentConfig)
                        .build();

                configEntity.setFechaCreacion(new Date());
                configEntity.setUsuarioCreacion(paymentEntity.getUsuarioCreacion());

                configEntity = paymentConfigRepository.save(configEntity);
                // Just to properly return the config information
                paymentEntity.setConfigs(List.of(configEntity));

                paymentNew = paymentMapper.entityTo(paymentEntity);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            log.info("SUCCESS CREATE PAYMENT WITH ID : " + paymentNew.getIdPayment());
            return paymentNew;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: " + e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        }
    }

    /**
     * Method that change status payment by complete payment
     * 
     * @param paymentCompleteDto
     * @return paymentDto
     */
    @Override
    public PaymentDto completePayment(PaymentCompleteDto paymentCompleteDto, Long orderId) {
        PaymentEntity paymentEntity = paymentRepository.findByIdPayment(paymentCompleteDto.getIdPayment());
        PaymentStatus paymentStatus = PaymentStatus.COMPLETED;
        PaymentStatus paymentStatusRejected = PaymentStatus.REJECTED;
        if (paymentEntity != null && !paymentEntity.getPaymentStatus().equals(paymentStatus)
                && !paymentEntity.getPaymentStatus().equals(paymentStatusRejected)) {
            return payWithCouponAndWithout(paymentEntity, paymentCompleteDto.getPublicCode(), orderId);
        } else {
            log.error("ERROR, PAYMENT NOT FOUND, MAYBE THE PAYMENT DOES NOT EXIST OR NOT VIGENT");
            throw new PasarelaPagosException("ERROR, PAYMENT NOT FOUND, MAYBE THE PAYMENT DOES NOT EXIST OR NOT VIGENT",
                    HttpStatus.NOT_FOUND);
        }
    }

    @Override
    public PaymentDto completePayment(PaymentEntity paymentEntity, Long orderId) {
        PaymentStatus paymentStatus = PaymentStatus.COMPLETED;
        PaymentStatus paymentStatusRejected = PaymentStatus.REJECTED;
        if (paymentEntity != null && !paymentEntity.getPaymentStatus().equals(paymentStatus)
                && !paymentEntity.getPaymentStatus().equals(paymentStatusRejected)) {
            return payWithCouponAndWithout(paymentEntity, paymentEntity.getPublicCode(), orderId);
        } else {
            log.error("ERROR, PAYMENT NOT FOUND, MAYBE THE PAYMENT DOES NOT EXIST OR NOT VIGENT");
            throw new PasarelaPagosException("ERROR, PAYMENT NOT FOUND, MAYBE THE PAYMENT DOES NOT EXIST OR NOT VIGENT",
                    HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Method that change status payment by rejected payment
     *
     * @param paymentEntity that will be rejected and reason like observation
     */
    @Override
    public void rejectPayment(PaymentEntity paymentEntity, String observation, String updateUsername, String email) {

        NaturalPersonDetailDTO personDetailDTO = personCom
                .searchNaturalPersonDetailByIdentification(paymentEntity.getIdentification(), token);

        if (paymentEntity != null && !paymentEntity.getPaymentStatus().equals(PaymentStatus.REJECTED)
                && !paymentEntity.getPaymentStatus().equals(PaymentStatus.COMPLETED)) {

            try {
                paymentEntity.setPaymentStatus(PaymentStatus.REJECTED);
                paymentEntity.setFechaActualizacion(new Date());
                paymentEntity.setObservation(observation);

                paymentEntity.setUsuarioActualizacion(updateUsername);
                PaymentCouponEntity paymentCouponEntity = paymentCouponRepository
                        .findPaymentCouponByIdPayment(paymentEntity.getIdPayment());

                NovaCourseConfiguration config = (NovaCourseConfiguration) paymentEntity.getConfigs().get(0)
                        .getConfig();

                Map<String, Object> keyBody = new HashMap<>();
                keyBody.put("configType", PaymentConfigurationEnum.NOVA_COURSE.toString());
                keyBody.put("crn", paymentEntity.getProductId());
                keyBody.put("lvlCode", config.getLvlCode());
                keyBody.put("termCode", config.getTermCode());
                keyBody.put("programCode", config.getProgramCode());

                ProductVirtualKeyEntity productVirtualKeyEntity = productVirtualKeyService.getOrCreateVirtualKey(
                        paymentEntity.getOrigin().getIdOrigin(),
                        keyBody);

                if (paymentCouponEntity != null) {
                    // paymentCouponEntity.setEstaActivo("N");
                    // paymentCouponEntity.setFechaActualizacion(new Date());
                    // paymentCouponEntity.setUsuarioActualizacion(username);

                    // What a horrible line I just wrote. I just want to add one to the limit of the
                    // coupon since the payment is being rejected
                    CouponCourseEntity couponCourseEntity = this.couponCourseRepository.findByCourseIdAndCouponId(
                            productVirtualKeyEntity.getIdProductKey(), paymentCouponEntity.getCoupon().getIdCoupon());
                    couponCourseEntity.setPersonLimit(couponCourseEntity.getPersonLimit() + 1);

                    // The idea is simple, since the payment its rejected, we have to put back the
                    // coupon, as far as I can tell the there is no need to also delete the payment
                    // coupon relationship howver the lines are above for convinience in case that
                    // is needed.
                    this.paymentCouponRepository.save(paymentCouponEntity);
                    this.couponCourseRepository.save(couponCourseEntity);
                }

                PaymentDto paymentDto = paymentMapper.entityTo(paymentRepository.save(paymentEntity));
                // NovaCourseConfiguration config = (NovaCourseConfiguration)
                // paymentEntity.getConfigs().get(0)
                // .getConfig();
                // String currentTerm = bannerService.getCurrentCountinuingEducationTerm();
                ContinuingEducationCourse courseOfferDTO = ((ArrayList<ContinuingEducationCourse>) bannerCom
                        .getCourseByCRN(config.getTermCode(), paymentDto.getProductId())).get(0);
                sendEmailService.sendEmailReject(personDetailDTO.getNames(),
                        Collections.singletonList(email),
                        paymentEntity.getPaymentStatus(), paymentEntity.getTotalAmount(),
                        paymentEntity.getPaymentOrder().getPlataformPay().getName(), observation,
                        paymentEntity.getIdPayment(),
                        courseOfferDTO.getCrseTitle(),
                        paymentEntity.getIdentification(),
                        LocalDate.now(),
                        courseOfferDTO.getCrn().toString());
                // return paymentDto;

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else {
            log.error("ERROR, PAYMENT NOT FOUND, MAYBE THE PAYMENT DOES NOT EXIST OR NOT VIGENT");
            throw new PasarelaPagosException("ERROR, PAYMENT NOT FOUND, MAYBE THE PAYMENT DOES NOT EXIST OR NOT VIGENT",
                    HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Method that upload image transfer payment to alfresco and save id image in
     * payment
     * 
     * @param paymentEntity
     * @return paymentDto
     */
    @Override
    public PaymentDto TransferPaymentPending(PaymentEntity paymentEntity, String email, String nameClient) {
        try {
            PaymentStatus paymentStatus = PaymentStatus.REVIEW;
            if (paymentEntity != null) {
                if (!paymentEntity.getPaymentStatus().equals(paymentStatus)) {
                    DatosSession datosSession = new DatosSession();
                    paymentEntity.setFechaActualizacion(new Date());
                    try {
                        paymentEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
                    } catch (Exception e) {
                        log.error(e.getMessage());
                        throw new RuntimeException(e);
                    }
                    paymentEntity.setPaymentStatus(paymentStatus);

                    // Check if coupon was applied
                    PaymentCouponEntity paymentCouponEntity = paymentCouponRepository
                            .findPaymentCouponByIdPayment(paymentEntity.getIdPayment());

                    if (paymentCouponEntity != null) {
                        BigDecimal discountValue = paymentCouponEntity.getDiscountAmount();
                        BigDecimal newPrice = paymentEntity.getOriginalAmount().subtract(discountValue);
                        paymentEntity.setTotalAmount(newPrice);
                        paymentEntity.setTotalDiscountAmount(discountValue);
                    }

                    NaturalPersonDetailDTO personDetailDTO = personCom
                            .searchNaturalPersonDetailByIdentification(paymentEntity.getIdentification(), token);

                    PaymentDto paymentDto = paymentMapper.entityTo(paymentRepository.save(paymentEntity));
                    NovaCourseConfiguration config = (NovaCourseConfiguration) paymentEntity.getConfigs().get(0)
                            .getConfig();

                    // String currentTerm = bannerService.getCurrentCountinuingEducationTerm();
                    ContinuingEducationCourse courseOfferDTO = ((ArrayList<ContinuingEducationCourse>) bannerCom
                            .getCourseByCRN(config.getTermCode(), paymentDto.getProductId())).get(0);
                    sendEmailService.sendEmail(personDetailDTO.getNames(),
                            Collections.singletonList(email),
                            paymentEntity.getPaymentStatus(), paymentEntity.getTotalAmount(),
                            paymentEntity.getPaymentOrder().getPlataformPay().getName(), courseOfferDTO.getCrseTitle(),
                            paymentEntity.getIdPayment(),
                            paymentEntity.getIdentification(),
                            LocalDate.now(),
                            courseOfferDTO.getCrn().toString());

                    String[] arrayEmail = administratorEmail.split(",");
                    List<String> listAdmnistratorEmail = Arrays.asList(arrayEmail);
                    sendEmailService.sendEmailAdministrator(listAdmnistratorEmail, paymentEntity.getPaymentStatus(),
                            paymentEntity.getTotalAmount(), nameClient,
                            paymentEntity.getPaymentOrder().getPlataformPay().getName(),
                            courseOfferDTO.getCrseTitle(), paymentEntity.getIdPayment(),
                            paymentEntity.getIdentification(),
                            LocalDate.now(),
                            courseOfferDTO.getCrn().toString());
                    return paymentDto;
                }
                log.error("ERROR, PAYMENT IS NOT IN STATUS REVISION");
                throw new PasarelaPagosException("ERROR, PAYMENT IS NOT IN STATUS REVISION", HttpStatus.NOT_FOUND);
            }
            log.error("ERROR, PAYMENT NOT FOUND BECAUSE THE PAYMENT DOES NOT EXIST OR NOT VIGENT");
            throw new PasarelaPagosException(
                    "ERROR, PAYMENT NOT FOUND BECAUSE THE PAYMENT DOES NOT EXIST OR NOT VIGENT", HttpStatus.NOT_FOUND);
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: " + e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: " + e.getMessage());
        }
    }

    /**
     * Method that list all payments pending by identification of student or client
     * 
     * @param identification
     * @return List<PaymentDto>
     */
    @Override
    public List<PaymentDto> ListAllPaymentPendingByIdentification(String identification) {
        List<PaymentEntity> listPaymentEntity = paymentRepository.ListAllPaymentsPending(identification);
        List<PaymentDto> listPayment = new ArrayList<>();
        for (PaymentEntity paymentEntity : listPaymentEntity) {
            try {
                listPayment.add(paymentMapper.entityTo(paymentEntity));
            } catch (MapperException e) {
                log.error("ERROR MAPPING ENTITY FOR PAYMENT: " + e.getMessage());
                throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
            }
        }
        return listPayment;
    }

    /**
     * Method that list all vigent payments by range of date
     * 
     * @param firstDate
     * @param secondDate
     * @return List<PaymentDto>
     */
    @Override
    public List<PaymentDto> ListAllPaymentsByDayRange(LocalDateTime firstDate, LocalDateTime secondDate) {
        try {
            List<PaymentEntity> listPaymentEntity = paymentRepository.ListAllPaymentsByDayRangeNoCanceled(firstDate,
                    secondDate);
            List<PaymentDto> listPayment = new ArrayList<>();
            for (PaymentEntity paymentEntity : listPaymentEntity) {
                listPayment.add(paymentMapper.entityTo(paymentEntity));
            }
            return listPayment;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: " + e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        }
    }

    /**
     * Method that list all vigent payments until current day
     * 
     * @return List<PaymentDto>
     */
    @Override
    public List<PaymentDto> ListAllPaymentsByCurrentDay() {
        try {
            List<PaymentEntity> listPaymentEntity = paymentRepository.ListAllPaymentsByCurrentDay();
            List<PaymentDto> listPayment = new ArrayList<>();
            for (PaymentEntity paymentEntity : listPaymentEntity) {
                listPayment.add(paymentMapper.entityTo(paymentEntity));
            }
            return listPayment;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: " + e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        }
    }

    /**
     * Method that logical delete payments by idPayment
     * 
     * @param idPayment
     * @return PaymentDto
     */
    @Override
    public PaymentDto deletePayment(Long idPayment) {
        try {
            DatosSession datosSession = new DatosSession();
            PaymentEntity paymentEntity = paymentRepository.findByIdPayment(idPayment);
            paymentEntity.setEstaActivo("N");
            paymentEntity.setFechaActualizacion(new Date());
            try {
                paymentEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            PaymentDto paymentNew = paymentMapper.entityTo(paymentRepository.save(paymentEntity));
            log.info("SUCCESS DELETE PAYMENT WITH ID : " + paymentNew.getIdPayment());
            return paymentNew;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: " + e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        }
    }

    /**
     * Method that set new payment
     * 
     * @param identification
     * @param personId
     * @param paymentStatus
     * @param originEntity
     * @param amount
     * @param discountAmount
     * @param totalAmount
     * @param vigent
     * @param usuario
     * @param productId
     * @param productName
     * @return PaymentEntity
     */
    public PaymentEntity setPaymentNew(String identification, Long personId,
            PaymentStatus paymentStatus, OriginEntity originEntity, BigDecimal amount,
            BigDecimal discountAmount, BigDecimal totalAmount, LocalDateTime vigent, String usuario, String productId,
            String productName) {
        PaymentEntity paymentEntity = new PaymentEntity();
        paymentEntity.setIdPerson(personId);
        paymentEntity.setIdentification(identification);
        paymentEntity.setPaymentStatus(paymentStatus);
        paymentEntity.setOrigin(originEntity);
        paymentEntity.setOriginalAmount(amount);
        paymentEntity.setTotalDiscountAmount(discountAmount);
        paymentEntity.setTotalAmount(totalAmount);
        paymentEntity.setVigent(vigent);
        paymentEntity.setFechaCreacion(new Date());
        paymentEntity.setUsuarioCreacion(usuario);
        paymentEntity.setProductId(productId);
        paymentEntity.setProductName(productName);
        paymentEntity.setEstaActivo("S");
        return paymentEntity;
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

    /**
     * Method that return origin by id origin
     * 
     * @param originId
     * @return originEntity
     */
    public OriginEntity originReturn(Long originId) {
        OriginEntity originEntity = originRepository.findByIdOrigin(originId);
        if (originEntity == null) {
            log.error("ERROR, ORIGIN NOT FOUND ");
            throw new PasarelaPagosException("ERROR, ORIGIN NOT FOUND ", HttpStatus.NOT_FOUND);
        } else {
            return originEntity;
        }

    }

    /**
     * Method that pay with coupon and without coupon
     * 
     * @param paymentEntity
     * @param payphoneTransactionId
     * @return PaymentDto
     */
    public PaymentDto payWithCouponAndWithout(PaymentEntity paymentEntity, String payphoneTransactionId, Long orderId) {

        PaymentCouponEntity paymentCouponEntity = paymentCouponRepository
                .findPaymentCouponByIdPayment(Long.valueOf(paymentEntity.getIdPayment()));
        BillDataEntity billNew = billDataRepository.findByIdPaymentOrder(orderId);

        if (paymentCouponEntity != null) {
            CouponEntity couponEntity = paymentCouponEntity.getCoupon();

            if (LocalDate.now().atStartOfDay().isAfter(couponEntity.getValidTo())
                    && !paymentEntity.getPaymentOrder().getPlataformPay().getName().equals("TRANSFERENCIA")) {
                log.error("ERROR, YOU CAN'T PAY BECAUSE THE COUPON EXPIRED");
                throw new PasarelaPagosException("ERROR, YOU CAN'T PAY BECAUSE THE COUPON EXPIRED",
                        HttpStatus.BAD_REQUEST);
            }

            PaymentDto paymentDtoNewWithCoupon = changeStatusPayment(paymentEntity, paymentCouponEntity,
                    payphoneTransactionId, billNew);
            return paymentDtoNewWithCoupon;

        }
        PaymentDto paymentDtoNewWithCoupon = changeStatusPayment(paymentEntity, null, payphoneTransactionId,
                billNew);
        return paymentDtoNewWithCoupon;

    }

    /**
     * Method that change status to complete payment
     * 
     * @param paymentEntity
     * @param paymentCouponEntity
     * @param payphoneTransactionId
     * @return
     */
    public PaymentDto changeStatusPayment(PaymentEntity paymentEntity, PaymentCouponEntity paymentCouponEntity,
            String payphoneTransactionId, BillDataEntity billData) {
        DatosSession datosSession = new DatosSession();
        NaturalPersonDetailDTO personDetailDTO = personCom
                .searchNaturalPersonDetailByIdentification(paymentEntity.getIdentification(), token);

        OriginEntity origin = paymentEntity.getOrigin();

        try {

            BigDecimal amontDiscount = (paymentCouponEntity == null) ? BigDecimal.valueOf(0L)
                    : paymentCouponEntity.getDiscountAmount();

            PaymentDto paymentDto = paymentMapper.entityTo(updateCanceledPay(amontDiscount, paymentEntity,
                    datosSession.recuperaUsuario(), payphoneTransactionId));

            NovaCourseConfiguration config = (NovaCourseConfiguration) paymentEntity.getConfigs().get(0)
                    .getConfig();
            // String currentTerm = bannerService.getCurrentCountinuingEducationTerm();

            // For the record, we had to launch this in a hurry, payments before 27/03/2025
            // where made specifically for "Idiomas" so the term will be 202550, I dont like
            // this fix but for now is ok
            // Parse March 26, 2025 into a Date
            // SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            // Date march272025 = sdf.parse("27/03/2025");
            // if (paymentEntity.getFechaCreacion().before(march272025))
            // currentTerm = "202550";

            ContinuingEducationCourse courseOfferDTO = ((ArrayList<ContinuingEducationCourse>) bannerCom
                    .getCourseByCRN(config.getTermCode(), paymentDto.getProductId())).get(0);

            // Send email to user
            sendEmailService.sendCompleteEmail(personDetailDTO.getNames(),
                    Collections.singletonList(billData.getEmail()),
                    paymentEntity.getPaymentStatus(), paymentEntity.getTotalAmount(),
                    paymentEntity.getPaymentOrder().getPlataformPay().getName(), courseOfferDTO.getCrseTitle(),
                    paymentEntity.getIdPayment(),
                    paymentEntity.getIdentification(),
                    LocalDate.now(),
                    courseOfferDTO.getCrn().toString());

            // In a future the payment will be conected directly to the virtualKey so we
            // dont have to build this manually
            Map<String, Object> keyBody = new HashMap<>();
            keyBody.put("configType", config.getConfigType());
            keyBody.put("crn", paymentEntity.getProductId());
            keyBody.put("lvlCode", config.getLvlCode());
            keyBody.put("termCode", config.getTermCode());
            keyBody.put("programCode", config.getProgramCode());

            ProductVirtualKeyEntity virtualKey = productVirtualKeyService.getVirtualKey(origin.getIdOrigin(), keyBody);

            if (virtualKey == null) {
                log.info("INFO: NO VIRTUAL KEY FOUND");
                // Send email to origin/sub-origin
                sendEmailService.sendEmailSuppliers(Collections.singletonList(origin.getEmail()),
                        paymentEntity.getPaymentStatus(),
                        paymentEntity.getTotalAmount(),
                        origin.getPersonInCharge(),
                        paymentEntity.getPaymentOrder().getPlataformPay().getName(),
                        courseOfferDTO.getCrseTitle(),
                        paymentEntity.getIdPayment(),
                        paymentEntity.getIdentification(),
                        LocalDate.now(),
                        courseOfferDTO.getCrn().toString());

                // Early return to avoid extra steps
                return paymentDto;
            }

            List<SubOriginEmailConfigEntity> emailConfigs = subOriginEmailConfigRepository
                    .findByVirtualKeyId(virtualKey.getIdProductKey());

            if (emailConfigs.size() == 0) {
                // Send email to origin/sub-origin
                log.info("INFO: NO VIRTUAL KEY FOUND WITH NO CONFIGS");
                sendEmailService.sendEmailSuppliers(Collections.singletonList(origin.getEmail()),
                        paymentEntity.getPaymentStatus(),
                        paymentEntity.getTotalAmount(),
                        origin.getPersonInCharge(),
                        paymentEntity.getPaymentOrder().getPlataformPay().getName(),
                        courseOfferDTO.getCrseTitle(),
                        paymentEntity.getIdPayment(),
                        paymentEntity.getIdentification(),
                        LocalDate.now(),
                        courseOfferDTO.getCrn().toString());

                // Early return to avoid extra steps
                return paymentDto;
            }

            // That 'var' makes me kind of uncomfortable
            for (var emailConfig : emailConfigs) {
                log.info("INFO: USING EMAIL CONFIGS");

                SubOriginEntity subOrigin = emailConfig.getSubOrigin();

                List<String> emails = subOrigin.getEmails().stream()
                        .map(SubOriginEmailEntity::getEmail)
                        .collect(Collectors.toCollection(ArrayList::new));

                if (virtualKey.getIncludeOriginEmail()) {
                    emails.add(origin.getEmail());
                }

                // Send email to origin/sub-origin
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
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: " + e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 
     * @param idPayment
     * @return PaymentDto
     */
    @Override
    public PaymentDto findPaymentById(Long idPayment) {
        try {
            PaymentEntity paymentEntity = paymentRepository.findByIdPayment(idPayment);
            PaymentDto payment = paymentMapper.entityTo(paymentEntity);
            log.info("SUCCESS FIND PAYMENT WITH ID : " + payment.getIdPayment());
            return payment;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: " + e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public PaymentDto cancelPaymentById(Long paymentId) {
        try {
            PaymentEntity paymentEntity = paymentRepository.findByIdPayment(paymentId);
            if (paymentEntity == null) {
                log.info("ERROR, PAYMENT NOT FOUND OR NOT VIGENT");
                throw new PasarelaPagosException(
                        "ERROR, PAYMENT NOT FOUND OR NOT VIGENT", HttpStatus.NOT_FOUND);
            }

            if (paymentEntity.getPaymentStatus() != PaymentStatus.PENDING) {
                log.info("ERROR, PAYMENT IS NOT PENDING");
                throw new PasarelaPagosException(
                        "ERROR, PAYMENT Is NOT PENDING", HttpStatus.BAD_REQUEST);
            }

            NovaCourseConfiguration config = (NovaCourseConfiguration) paymentEntity.getConfigs().get(0)
                    .getConfig();

            PaymentCouponEntity paymentCouponEntity = paymentCouponRepository.findPaymentCouponByIdPayment(paymentId);

            Map<String, Object> keyBody = new HashMap<>();
            keyBody.put("configType", config.getConfigType());
            keyBody.put("crn", paymentEntity.getProductId());
            keyBody.put("lvlCode", config.getLvlCode());
            keyBody.put("termCode", config.getTermCode());
            keyBody.put("programCode", config.getProgramCode());

            ProductVirtualKeyEntity virtualKey = productVirtualKeyService
                    .getVirtualKey(paymentEntity.getOrigin().getIdOrigin(), keyBody);

            // If the payment had a coupon applied we have to remove it
            if (paymentCouponEntity != null) {
                paymentCouponEntity.setEstaActivo("N");
                CouponCourseEntity couponCourseEntity = couponCourseRepository.findByCourseIdAndCouponId(
                        virtualKey.getIdProductKey(), paymentCouponEntity.getCoupon().getIdCoupon());
                couponCourseEntity.setPersonLimit(couponCourseEntity.getPersonLimit() + 1);

                paymentCouponRepository.save(paymentCouponEntity);
                couponCourseRepository.save(couponCourseEntity);
            }

            paymentEntity.setPaymentStatus(PaymentStatus.CANCELED);
            paymentEntity = paymentRepository.save(paymentEntity);

            return paymentMapper.entityTo(paymentEntity);

        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR" +
                    " PAYMENT: " + e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        }
    }

    @Override
    public List<PaymentDataInformationDTO> listAllPaymentsPendingByIdentification(String identification) {
        return paymentRepository.findPendingPaymentsByIdentification(identification).stream()
                .peek(payment -> {
                    if (payment.getPublicCode() == null || payment.getPublicCode().isEmpty()) {
                        payment.setPublicCode(UUID.randomUUID().toString());
                    }
                    paymentRepository.save(payment);
                })
                .map(paymentDataInformationMapper::toPaymentDataInformationDTO)
                .toList();
    }

    @Override
    public List<PaymentDataInformationDTO> listAllPaymentsPendingByIdentificationByNova(String bannerId,
            String identification) {
        log.info("Buscando pagos pendientes por Banner ID: {}", bannerId);

        List<PaymentDataInformationDTO> result = new ArrayList<>();

        // 1. Deudas pendientes (tipo C sin recibo)
        List<BannerFinancialTransaction> outstandingDebts = bannerFinancialTransactionService
                .getTransactionsTypeCWithoutReceiptByBannerId(bannerId);

        // 2. Obtener todos los descuentos del estudiante
        List<BannerFinancialTransaction> allDiscounts = bannerFinancialTransactionService
                .getDiscountsByBannerId(bannerId);

        // 3. Filtrar descuentos no aplicados (tranNumberPaid == null)
        List<BannerFinancialTransaction> unappliedDiscounts = allDiscounts.stream()
                .filter(d -> d.getTranNumberPaid() == null)
                .toList();

        // DEBUG
        log.info("Deudas encontradas: {}", outstandingDebts.size());

        for (BannerFinancialTransaction debt : outstandingDebts) {
            String productId = String.valueOf(debt.getTransferNumber());

            // ⬇️ Verificar fecha máxima de pago para el termCode
            Optional<LocalDateTime> maxDateOpt = configurationBannerPaymentOrdersService
                    .getMaxDateIfAfterNowByTermCode(debt.getTermCode());

            if (maxDateOpt.isEmpty()) {
                log.info("La fecha máxima de pago para termCode={} ya expiró. Se omite la deuda: {}",
                        debt.getTermCode(), productId);
                continue; // no incluimos esta deuda
            }

            // 2. Creamos NovaPaymentConfiguration
            NovaPaymentConfiguration config = new NovaPaymentConfiguration();
            config.setTermCode(debt.getTermCode());
            config.setBannerId(bannerId);
            config.setTransferNumber(debt.getTransferNumber());
            config.setConfigType(PaymentConfigurationEnum.NOVA_PAYMENT.name());

            String configJson;
            try {
                ObjectMapper mapper = new ObjectMapper();
                configJson = mapper.writeValueAsString(config);
            } catch (Exception e) {
                throw new RuntimeException("Error serializando configuración a JSON", e);
            }

            // 3. Verificamos si ya existe un pago con esta configuración
            List<PaymentEntity> existingPayments = paymentRepository.findPaymentsByIdentificationAndProductId(bannerId,
                    productId, configJson);

            PaymentEntity paymentEntity;

            if (existingPayments.isEmpty()) {
                log.info("Creando nuevo Payment para deuda: {}", productId);

                OriginEntity origin = originRepository.findByIdOrigin(4L);

                BigDecimal amount = BigDecimal.valueOf(debt.getAmount());
                BigDecimal discountAmount = BigDecimal.ZERO;

                LocalDateTime vigent = maxDateOpt.get();
                String usuario = "system";
                NaturalPersonDetailDTO person = personCom.searchNaturalPersonDetailByIdentification(identification,
                        token);

                // 4. Creamos y guardamos el PaymentEntity
                paymentEntity = setPaymentNew(
                        identification,
                        person.getPersonId(),
                        PaymentStatus.PENDING,
                        origin,
                        amount,
                        discountAmount,
                        amount,
                        vigent,
                        usuario,
                        productId,
                        debt.getDescription());

                paymentEntity = paymentRepository.save(paymentEntity);

                // 5. Creamos y guardamos PaymentConfigEntity
                PaymentConfigEntity configEntity = PaymentConfigEntity.builder()
                        .payment(paymentEntity)
                        .configType(PaymentConfigurationEnum.NOVA_PAYMENT.name())
                        .config(config)
                        .build();

                configEntity.setFechaCreacion(new Date());
                configEntity.setUsuarioCreacion(usuario);

                configEntity = paymentConfigRepository.save(configEntity);

                paymentEntity.setConfigs(List.of(configEntity));

                log.info("Payment creado con ID: {}", paymentEntity.getIdPayment());

            } else {
                paymentEntity = existingPayments.get(0);
                log.info("Payment ya existente para deuda: {}", productId);
            }

            // 6. Mapear a DTO para respuesta
            PaymentDataInformationDTO dto = paymentDataInformationMapper.toPaymentDataInformationDTO(paymentEntity);

            result.add(dto);
        }

        return result;
    }

    @Override
    public List<PaymentEntity> findPaymentsByPublicCode(List<String> publicCodes) {
        return paymentRepository.findByPublicCodeIn(publicCodes);
    }

    @Override
    public void reversePaymentByID(String publicCodePayment) {
        PaymentEntity paymentEntity = paymentRepository.findByPublicCode(publicCodePayment);
        if (paymentEntity == null) {
            log.info("ERROR, PAYMENT NOT FOUND OR NOT VIGENT");
            throw new PasarelaPagosException(
                    "ERROR, PAYMENT NOT FOUND OR NOT VIGENT", HttpStatus.NOT_FOUND);
        }

        if (paymentEntity.getPaymentStatus() != PaymentStatus.COMPLETED) {
            log.info("ERROR, PAYMENT IS NOT COMPLETED");
            throw new PasarelaPagosException(
                    "ERROR, PAYMENT Is NOT COMPLETED", HttpStatus.BAD_REQUEST);
        }
        PaymentCouponEntity paymentCouponEntity = paymentCouponRepository
                .findPaymentCouponByIdPayment(paymentEntity.getIdPayment());

        NovaCourseConfiguration config = (NovaCourseConfiguration) paymentEntity.getConfigs().get(0)
                .getConfig();

        Map<String, Object> keyBody = new HashMap<>();
        keyBody.put("configType", config.getConfigType());
        keyBody.put("crn", paymentEntity.getProductId());
        keyBody.put("lvlCode", config.getLvlCode());
        keyBody.put("termCode", config.getTermCode());
        keyBody.put("programCode", config.getProgramCode());

        ProductVirtualKeyEntity virtualKey = productVirtualKeyService
                .getVirtualKey(paymentEntity.getOrigin().getIdOrigin(), keyBody);

        // If the payment had a coupon applied we have to remove it
        if (paymentCouponEntity != null) {
            paymentCouponEntity.setEstaActivo("N");
            CouponCourseEntity couponCourseEntity = couponCourseRepository.findByCourseIdAndCouponId(
                    virtualKey.getIdProductKey(), paymentCouponEntity.getCoupon().getIdCoupon());
            couponCourseEntity.setPersonLimit(couponCourseEntity.getPersonLimit() + 1);

            paymentCouponRepository.save(paymentCouponEntity);
            couponCourseRepository.save(couponCourseEntity);
        }
        paymentEntity.setPaymentStatus(PaymentStatus.REVERSED);
        // TODO cancelar la matricula o informar al dueño del pago que el pago ha sido
        // reversado para que realice la acción correspondiente
        paymentRepository.save(paymentEntity);
    }

    @Override
    public List<PaymentEntity> findPaymentsByIDs(List<Long> paymentIds) {
        return paymentRepository.findByIdPaymentIn(paymentIds);
    }

    @Override
    public void onAppelPayment(PaymentEntity payment, String observation, String updateUsername, String email) {
        try {
            if (payment != null) {
                PaymentStatus targetStatus = PaymentStatus.ON_APPEAL;

                if (!payment.getPaymentStatus().equals(targetStatus)) {
                    // Actualizar información del pago
                    payment.setFechaActualizacion(new Date());
                    payment.setUsuarioActualizacion(updateUsername);
                    payment.setPaymentStatus(targetStatus);
                    payment.setObservation(observation);

                    // Aplicar lógica adicional para cupones si es necesario
                    PaymentCouponEntity paymentCouponEntity = paymentCouponRepository
                            .findPaymentCouponByIdPayment(payment.getIdPayment());

                    if (paymentCouponEntity != null) {
                        BigDecimal discountValue = paymentCouponEntity.getDiscountAmount();
                        BigDecimal newPrice = payment.getOriginalAmount().subtract(discountValue);
                        payment.setTotalAmount(newPrice);
                        payment.setTotalDiscountAmount(discountValue);
                    }

                    // Obtener detalles de la persona
                    NaturalPersonDetailDTO personDetailDTO = personCom
                            .searchNaturalPersonDetailByIdentification(payment.getIdentification(), token);

                    // Guardar los cambios en el repositorio
                    PaymentEntity entity = paymentRepository.save(payment);
                    NovaCourseConfiguration config = (NovaCourseConfiguration) entity.getConfigs().get(0)
                            .getConfig();

                    // Enviar notificación por correo electrónico
                    // String currentTerm = bannerService.getCurrentCountinuingEducationTerm();
                    ContinuingEducationCourse courseOfferDTO = ((ArrayList<ContinuingEducationCourse>) bannerCom
                            .getCourseByCRN(config.getTermCode(), payment.getProductId())).get(0);
                    sendEmailService.sendEmailOnAppel(personDetailDTO.getNames(),
                            Collections.singletonList(email),
                            payment.getPaymentStatus(), payment.getTotalAmount(),
                            payment.getPaymentOrder().getPlataformPay().getName(), courseOfferDTO.getCrseTitle(),
                            payment.getIdPayment(),
                            payment.getIdentification(),
                            LocalDate.now(),
                            courseOfferDTO.getCrn().toString(), observation);
                } else {
                    log.error("ERROR, PAYMENT ALREADY IN ON_APPEAL STATUS");
                    throw new PasarelaPagosException("ERROR, PAYMENT ALREADY IN ON_APPEAL STATUS",
                            HttpStatus.BAD_REQUEST);
                }
            } else {
                log.error("ERROR, PAYMENT NOT FOUND OR NOT VIGENT");
                throw new PasarelaPagosException("ERROR, PAYMENT NOT FOUND OR NOT VIGENT", HttpStatus.NOT_FOUND);
            }
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: {}", e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: " + e.getMessage());
        } catch (Exception e) {
            log.error("ERROR PROCESSING ON_APPEL_PAYMENT: {}", e.getMessage(), e);
            throw new RuntimeException("ERROR PROCESSING ON_APPEL_PAYMENT: " + e.getMessage(), e);
        }
    }

    @Override
    public void setAppealUnderReview(PaymentEntity paymentEntity, String usuarioActualizacion, String emailCLient,
            String nameClient) {
        paymentEntity.setPaymentStatus(PaymentStatus.APPEAL_UNDER_REVIEW);
        paymentEntity.setFechaActualizacion(new Date());
        paymentEntity.setUsuarioActualizacion(usuarioActualizacion);
        NaturalPersonDetailDTO personDetailDTO = personCom
                .searchNaturalPersonDetailByIdentification(paymentEntity.getIdentification(), token);

        PaymentDto paymentDto = paymentMapper.entityTo(paymentRepository.save(paymentEntity));
        NovaCourseConfiguration config = (NovaCourseConfiguration) paymentEntity.getConfigs().get(0)
                .getConfig();
        // String currentTerm = bannerService.getCurrentCountinuingEducationTerm();
        ContinuingEducationCourse courseOfferDTO = ((ArrayList<ContinuingEducationCourse>) bannerCom
                .getCourseByCRN(config.getTermCode(), paymentEntity.getProductId())).get(0);
        sendEmailService.sendEmail(personDetailDTO.getNames(),
                Collections.singletonList(emailCLient),
                paymentEntity.getPaymentStatus(), paymentEntity.getTotalAmount(),
                paymentEntity.getPaymentOrder().getPlataformPay().getName(), courseOfferDTO.getCrseTitle(),
                paymentEntity.getIdPayment(),
                paymentEntity.getIdentification(),
                LocalDate.now(),
                courseOfferDTO.getCrn().toString());

        String[] arrayEmail = administratorEmail.split(",");
        List<String> listAdmnistratorEmail = Arrays.asList(arrayEmail);
        sendEmailService.sendEmailAdministrator(listAdmnistratorEmail, paymentEntity.getPaymentStatus(),
                paymentEntity.getTotalAmount(), nameClient,
                paymentEntity.getPaymentOrder().getPlataformPay().getName(),
                courseOfferDTO.getCrseTitle(), paymentEntity.getIdPayment(),
                paymentEntity.getIdentification(),
                LocalDate.now(),
                courseOfferDTO.getCrn().toString());
    }

    @Override
    public void setPaymentsAndOrdersToExpiredState() {
        // Buscar todos los pagos caducados
        List<PaymentEntity> expiredPayments = paymentRepository.findExpiredPayments();

        expiredPayments.forEach(payment -> {
            payment.setPaymentStatus(PaymentStatus.EXPIRED);
            paymentRepository.save(payment);

            PaymentOrderEntity paymentOrder = payment.getPaymentOrder();
            if (paymentOrder != null && !isOrderInFinalState(paymentOrder)) {
                paymentOrder.setPaymentOrderStatus(PaymentOrderStatus.EXPIRED);
                paymentOrderRepository.save(paymentOrder);
            }
        });
    }

    @Override
    public List<PaymentDto> findPaymentByIdentificationAndProduct(String identification, String productId,
            PaymentConfiguration config) {

        ObjectMapper mapper = new ObjectMapper();
        String configJson = "{}";
        try {
            configJson = mapper.writeValueAsString(config);
        } catch (JsonProcessingException e) {
            log.info("ERROR: IF YOU ARE WATCHING THIS, A COSMIC RAY FLIPPED A BIT OR SOMETHING");
            throw new PasarelaPagosException("No existe pago relacionado a matricula", HttpStatus.NOT_FOUND);
        }

        List<PaymentEntity> payments = paymentRepository.findPaymentsByIdentificationAndProductId(identification,
                productId, configJson);
        // List<PaymentEntity> payments =
        // paymentRepository.findPaymentsByIdentificationAndProductId(identification,
        // productId);
        System.out.println(payments.size());
        if (payments.size() == 0)
            throw new PasarelaPagosException("No existe pago relacionado a matricula", HttpStatus.NOT_FOUND);

        return payments.stream().map(paymentMapper::entityTo).toList();
    }

    @Override
    public Integer getAviableSeats(Integer productId, String periodo) {
        // TODO: Obtener el periodo vigente de educación continua desde un endpoint
        // por ahora el periodo se conforma por el año actual mas "00"... deberia
        // mantenerse en un endpoin tho
        // String periodo = bannerService.getCurrentCountinuingEducationTerm(); // Esto
        // debería obtenerse dinámicamente

        System.out.println("before banner");
        List<ContinuingEducationCourse> courses;
        // Obtener los cursos activos del periodo de educación continua
        try {
            courses = bannerCom.getActiveCRN(periodo);
            System.out.println("after banner");
        } catch (Exception e) {
            System.out.println(e);
            throw e;
        }

        // Buscar el curso correspondiente al `productId`
        ContinuingEducationCourse course = courses.stream()
                .filter(c -> c.getCrn().equals(productId))
                .findFirst()
                .orElseThrow(() -> new PasarelaPagosException("El curso no existe o el CRN es incorrecto",
                        HttpStatus.NOT_FOUND));

        // Obtener los pagos en estado de reserva (REVIEW, ON_APPEAL,
        // APPEAL_UNDER_REVIEW)
        List<PaymentEntity> paymentsReserved = paymentRepository.findPaymentsByProductIdAndStatus(productId.toString());

        // Calcular los cupos disponibles restando los cupos reservados
        int availableSeats = course.getSeatsAvailable() - paymentsReserved.size();

        // Si el número de cupos disponibles es negativo, retornar 0 (para evitar
        // valores incorrectos)
        return Math.max(availableSeats, 0);
    }

    private boolean isOrderInFinalState(PaymentOrderEntity paymentOrder) {
        return paymentOrder.getPaymentOrderStatus() == PaymentOrderStatus.CANCELED ||
                paymentOrder.getPaymentOrderStatus() == PaymentOrderStatus.COMPLETED ||
                paymentOrder.getPaymentOrderStatus() == PaymentOrderStatus.REJECTED ||
                paymentOrder.getPaymentOrderStatus() == PaymentOrderStatus.REVIEW ||
                paymentOrder.getPaymentOrderStatus() == PaymentOrderStatus.ON_APPEAL ||
                paymentOrder.getPaymentOrderStatus() == PaymentOrderStatus.APPEAL_UNDER_REVIEW;
    }

}
