package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentDataInformationMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentMapper;
import ec.edu.ucuenca.mspasarelapagos.comunication.AlfrescoCom;
import ec.edu.ucuenca.mspasarelapagos.comunication.PersonCom;
import ec.edu.ucuenca.mspasarelapagos.comunication.WebCom;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.*;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransferEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.repository.BillDataRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentCouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentTransferRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PlataformPayRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import ec.edu.ucuenca.mspasarelapagos.service.SendEmailService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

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

    @Value("${code_file_alfresco}")
    private String code_file_alfresco;
    @Value("${administratorEmail}")
    private String administratorEmail;
    private final PaymentRepository paymentRepository;
    private final PlataformPayRepository plataformPayRepository;
    private final OriginRepository originRepository;
    private final PaymentCouponRepository paymentCouponRepository;
    private final PaymentTransferRepository paymentTransferRepository;
    private final CouponCourseRepository couponCourseRepository;
    private final BillDataRepository billDataRepository;
    private final PaymentMapper paymentMapper;
    private final AlfrescoCom alfrescoCom;
    private final PersonCom personCom;
    private final SendEmailService sendEmailService;
    private final WebCom webCom;
    private final PaymentDataInformationMapper paymentDataInformationMapper;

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
            PaymentDto paymentNew = null;
            String identification = paymentCreate.getIdentification();
            NaturalPersonDetailDTO person = personCom.searchNaturalPersonByIdentification(identification, "noToken");
            int hourVigent = paymentCreate.getHourVigent();
            try {

                // Creating a new payment is not that smooth with a mapper, so manual it is
                PaymentEntity paymentEntity = setPaymentNew(identification, person.getPersonId(), paymentStatus,
                        originEntity, originalAmount, zero, originalAmount, now.plusHours(hourVigent),
                        datosSession.recuperaUsuario(), paymentCreate.getProductId(), paymentCreate.getProductName(),
                        paymentCreate.getNotificationEmail());

                // By default all payments take payphone as platform
                // Dont forget that id=2 is for payphone, the L is just to make it a long :v
                // UPDATE 09/01/2025: Rouse said no default v:
                // PlataformPayEntity payphoneEntity =
                // plataformPayRepository.findByIdPlataformPay(2L);
                // paymentEntity.setPlataformPay(payphoneEntity);

                paymentNew = paymentMapper.entityTo(paymentRepository.save(
                        paymentEntity));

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
    public PaymentDto completePayment(PaymentCompleteDto paymentCompleteDto) {
        PaymentEntity paymentEntity = paymentRepository.findByIdPayment(paymentCompleteDto.getIdPayment());
        PaymentStatus paymentStatus = PaymentStatus.COMPLETED;
        PaymentStatus paymentStatusRejected = PaymentStatus.REJECTED;
        if (paymentEntity != null && !paymentEntity.getPaymentStatus().equals(paymentStatus)
                && !paymentEntity.getPaymentStatus().equals(paymentStatusRejected)) {
            return payWithCouponAndWithout(paymentEntity, paymentCompleteDto.getPublicCode());
        } else {
            log.error("ERROR, PAYMENT NOT FOUND, MAYBE THE PAYMENT DOES NOT EXIST OR NOT VIGENT");
            throw new PasarelaPagosException("ERROR, PAYMENT NOT FOUND, MAYBE THE PAYMENT DOES NOT EXIST OR NOT VIGENT",
                    HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Method that change status payment by rejected payment
     *
     * @param rejectPayment that will be rejected and reason like observation
     * @return paymentDto
     */
    @Override
    public PaymentDto rejectPayment(RejectPaymentDto rejectPayment) {
        PaymentEntity paymentEntity = paymentRepository.findByIdPayment(rejectPayment.getIdPayment());
        BillDataEntity billData = billDataRepository.findByIdPaymentOrder(rejectPayment.getIdPayment());

        NaturalPersonDetailDTO personDetailDTO = personCom
                .searchNaturalPersonByIdentification(paymentEntity.getIdentification(), "noToken");

        System.out.println(personDetailDTO.getFirstNames());

        if (paymentEntity != null && !paymentEntity.getPaymentStatus().equals(PaymentStatus.REJECTED)
                && !paymentEntity.getPaymentStatus().equals(PaymentStatus.COMPLETED)) {

            try {
                DatosSession datosSession = new DatosSession();
                paymentEntity.setPaymentStatus(PaymentStatus.REJECTED);
                paymentEntity.setFechaActualizacion(new Date());
                paymentEntity.setObservation(rejectPayment.getObservation());

                String username = datosSession.recuperaUsuario();

                paymentEntity.setUsuarioActualizacion(username);
                PaymentCouponEntity paymentCouponEntity = paymentCouponRepository
                        .findPaymentCouponByIdPayment(paymentEntity.getIdPayment());

                if (paymentCouponEntity != null) {
                    // paymentCouponEntity.setEstaActivo("N");
                    // paymentCouponEntity.setFechaActualizacion(new Date());
                    // paymentCouponEntity.setUsuarioActualizacion(username);

                    // What a horrible line I just wrote. I just want to add one to the limit of the
                    // coupon since the payment is being rejected
                    CouponCourseEntity couponCourseEntity = this.couponCourseRepository.findByCourseIdAndCouponId(
                            paymentEntity.getProductId(), paymentCouponEntity.getCoupon().getIdCoupon());
                    couponCourseEntity.setPersonLimit(couponCourseEntity.getPersonLimit() + 1);

                    // The idea is simple, since the payment its rejected, we have to put back the
                    // coupon, as far as I can tell the there is no need to also delete the payment
                    // coupon relationship howver the lines are above for convinience in case that
                    // is needed.
                    this.paymentCouponRepository.save(paymentCouponEntity);
                    this.couponCourseRepository.save(couponCourseEntity);
                }

                PaymentDto paymentDto = paymentMapper.entityTo(paymentRepository.save(paymentEntity));
                CourseOfferDTO courseOfferDTO = webCom.sendCourse(paymentDto.getProductId());
                sendEmailService.sendEmailReject(personDetailDTO.getFirstNames(),
                        Collections.singletonList(billData.getEmail()),
                        paymentEntity.getPaymentStatus(), paymentEntity.getTotalAmount(),
                        paymentEntity.getPlataformPay().getName(), rejectPayment.getObservation(),
                        paymentEntity.getIdPayment(),
                        courseOfferDTO.getCrse_title(),
                        paymentEntity.getIdentification(),
                        LocalDate.now(),
                        courseOfferDTO.getCrn());
                return paymentDto;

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
     * Method that change type plataform pay
     * 
     * @param idPayment
     * @param idTypePlataformPay
     * @return paymentDto
     */
    @Override
    public PaymentDto changeTypePlataformPay(Long idPayment, Long idTypePlataformPay) {
        PlataformPayEntity plataformPayEntity = plataformPayReturn(idTypePlataformPay);
        PaymentEntity paymentEntity = paymentRepository.findByIdPayment(idPayment);
        if (paymentEntity == null) {
            log.error("ERROR, PAYMENT NOT FOUND BECAUSE THE PAYMENT DOES NOT EXIST OR NOT VIGENT");
            throw new PasarelaPagosException(
                    "ERROR, PAYMENT NOT FOUND BECAUSE THE PAYMENT DOES NOT EXIST OR NOT VIGENT", HttpStatus.NOT_FOUND);
        } else {
            DatosSession datosSession = new DatosSession();
            paymentEntity.setPlataformPay(plataformPayEntity);
            paymentEntity.setFechaActualizacion(new Date());
            try {
                paymentEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return paymentMapper.entityTo(paymentRepository.save(paymentEntity));
        }
    }

    /**
     * Method that upload image transfer payment to alfresco and save id image in
     * payment
     * 
     * @param paymentTransferPendingDto
     * @return paymentDto
     */
    @Override
    public PaymentDto TransferPaymentPending(PaymentTransferPendingDto paymentTransferPendingDto) {
        try {

            PaymentTransferEntity paymentTransfer = paymentTransferRepository
                    .findPaymentTransferByIdPayment(paymentTransferPendingDto.getIdPayment());
            // We MUST have the transfer details before setting a transfer as review
            // otherwise we cannot contrast with the bank.
            // In other words, if no data, we are in trouble
            if (paymentTransfer == null) {
                log.error("ERROR, NO PAYMENT-TRANSFER FOUND");
                throw new PasarelaPagosException("ERROR, NO PAYMENT-TRANSFER FOUND", HttpStatus.CONFLICT);
            }

            PaymentEntity paymentEntity = paymentRepository.findByIdPayment(paymentTransferPendingDto.getIdPayment());
            BillDataEntity billData = billDataRepository.findByIdPaymentOrder(paymentTransferPendingDto.getIdPayment());
            PaymentStatus paymentStatus = PaymentStatus.REVIEW;
            if (paymentEntity != null) {
                if (!paymentEntity.getPaymentStatus().equals(paymentStatus)) {
                    JSONObject jsonToSend = new JSONObject();
                    jsonToSend.put("codigoCarpetaPadre", code_file_alfresco);
                    jsonToSend.put("nombreCarpetaHijo", paymentEntity.getIdentification());
                    String jsonFile = jsonToSend.toString();
                    MultipartFile multipartFile = paymentTransferPendingDto.getFileImage();
                    ResponseAlfrescoDto responseAlfrescoDto = alfrescoCom.uploadImage(multipartFile, jsonFile);
                    DatosSession datosSession = new DatosSession();
                    paymentEntity.setFechaActualizacion(new Date());
                    try {
                        paymentEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
                    } catch (Exception e) {
                        log.error(e.getMessage());
                        throw new RuntimeException(e);
                    }
                    paymentEntity.setImageId(responseAlfrescoDto.getId());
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
                            .searchNaturalPersonByIdentification(paymentEntity.getIdentification(), "noToken");

                    System.out.println(personDetailDTO.getFirstNames());

                    PaymentDto paymentDto = paymentMapper.entityTo(paymentRepository.save(paymentEntity));
                    CourseOfferDTO courseOfferDTO = webCom.sendCourse(paymentDto.getProductId());
                    sendEmailService.sendEmail(personDetailDTO.getFirstNames() + " " + personDetailDTO.getLastNames(),
                            Collections.singletonList(billData.getEmail()),
                            paymentEntity.getPaymentStatus(), paymentEntity.getTotalAmount(),
                            paymentEntity.getPlataformPay().getName(), courseOfferDTO.getCrse_title(),
                            paymentEntity.getIdPayment(),
                            paymentEntity.getIdentification(),
                            LocalDate.now(),
                            courseOfferDTO.getCrn());
                    String nameClient = billData.getFirstName() + " " + billData.getLastName();
                    String[] arrayEmail = administratorEmail.split(",");
                    List<String> listAdmnistratorEmail = Arrays.asList(arrayEmail);
                    sendEmailService.sendEmailAdministrator(listAdmnistratorEmail, paymentEntity.getPaymentStatus(),
                            paymentEntity.getTotalAmount(), nameClient, paymentEntity.getPlataformPay().getName(),
                            courseOfferDTO.getCrse_title(), paymentEntity.getIdPayment(),
                            paymentEntity.getIdentification(),
                            LocalDate.now(),
                            courseOfferDTO.getCrn());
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
            String productName ,String notificationEmail) {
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
        paymentEntity.setNotificationEmail(notificationEmail);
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
     * Method that return plataform pay by id plataform pay
     * 
     * @param plataformPayId
     * @return PlataformPayEntity
     */
    public PlataformPayEntity plataformPayReturn(Long plataformPayId) {
        PlataformPayEntity plataformPayEntity = plataformPayRepository.findByIdPlataformPay(plataformPayId);
        if (plataformPayEntity == null) {
            log.error("ERROR, PLATAFORM PAY NOT FOUND ");
            throw new PasarelaPagosException("ERROR, PLATAFORM PAY NOT FOUND ", HttpStatus.NOT_FOUND);
        } else {
            return plataformPayEntity;
        }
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
    public PaymentDto payWithCouponAndWithout(PaymentEntity paymentEntity, String payphoneTransactionId) {
        PaymentCouponEntity paymentCouponEntity = paymentCouponRepository
                .findPaymentCouponByIdPayment(Long.valueOf(paymentEntity.getIdPayment()));

        BillDataEntity billNew = billDataRepository.findByIdPaymentOrder(paymentEntity.getIdPayment());

        if (paymentCouponEntity != null) {
            CouponEntity couponEntity = paymentCouponEntity.getCoupon();

            if (LocalDate.now().atStartOfDay().isAfter(couponEntity.getValidTo())
                    && !paymentEntity.getPlataformPay().getName().equals("TRANSFERENCIA")) {
                log.error("ERROR, YOU CAN'T PAY BECAUSE THE COUPON EXPIRED");
                throw new PasarelaPagosException("ERROR, YOU CAN'T PAY BECAUSE THE COUPON EXPIRED",
                        HttpStatus.NOT_FOUND);
            } else {
                PaymentDto paymentDtoNewWithCoupon = changeStatusPayment(paymentEntity, paymentCouponEntity,
                        payphoneTransactionId, billNew);
                return paymentDtoNewWithCoupon;
            }
        } else {
            PaymentDto paymentDtoNewWithCoupon = changeStatusPayment(paymentEntity, null, payphoneTransactionId,
                    billNew);
            return paymentDtoNewWithCoupon;
        }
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
                .searchNaturalPersonByIdentification(paymentEntity.getIdentification(), "noToken");

        try {

            BigDecimal amontDiscount = (paymentCouponEntity == null) ? BigDecimal.valueOf(0L)
                    : paymentCouponEntity.getDiscountAmount();

            PaymentDto paymentDto = paymentMapper.entityTo(updateCanceledPay(amontDiscount, paymentEntity,
                    datosSession.recuperaUsuario(), payphoneTransactionId));
            CourseOfferDTO courseOfferDTO = webCom.sendCourse(paymentDto.getProductId());
            sendEmailService.sendCompleteEmail(personDetailDTO.getFirstNames() + " " + personDetailDTO.getLastNames(),
                    Collections.singletonList(billData.getEmail()),
                    paymentEntity.getPaymentStatus(), paymentEntity.getTotalAmount(),
                    paymentEntity.getPlataformPay().getName(), courseOfferDTO.getCrse_title(),
                    paymentEntity.getIdPayment(),
                    paymentEntity.getIdentification(),
                    LocalDate.now(),
                    courseOfferDTO.getCrn());
            sendEmailService.sendEmailSuppliers(Collections.singletonList(billData.getEmail()),
                    paymentEntity.getPaymentStatus(),
                    paymentEntity.getTotalAmount(),
                    personDetailDTO.getFirstNames() + " " + personDetailDTO.getLastNames(),
                    paymentEntity.getPlataformPay().getName(),
                    courseOfferDTO.getCrse_title(),
                    paymentEntity.getIdPayment(),
                    paymentEntity.getIdentification(),
                    LocalDate.now(),
                    courseOfferDTO.getCrn());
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
            PaymentDto payment = paymentMapper.entityTo(paymentRepository.save(paymentEntity));
            log.info("SUCCESS FIND PAYMENT WITH ID : " + payment.getIdPayment());
            return payment;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: " + e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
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

            PaymentCouponEntity paymentCouponEntity = paymentCouponRepository.findPaymentCouponByIdPayment(paymentId);

            // If the payment had a coupon applied we have to remove it
            if (paymentCouponEntity != null) {
                paymentCouponEntity.setEstaActivo("N");
                CouponCourseEntity couponCourseEntity = couponCourseRepository.findByCourseIdAndCouponId(
                        paymentEntity.getProductId(), paymentCouponEntity.getCoupon().getIdCoupon());
                couponCourseEntity.setPersonLimit(couponCourseEntity.getPersonLimit() + 1);

                paymentCouponRepository.save(paymentCouponEntity);
                couponCourseRepository.save(couponCourseEntity);
            }

            paymentEntity.setPaymentStatus(PaymentStatus.CANCELED);
            paymentEntity = paymentRepository.save(paymentEntity);

            return paymentMapper.entityTo(paymentEntity);

        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: " + e.getMessage());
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
                .collect(Collectors.toList());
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
        PaymentCouponEntity paymentCouponEntity = paymentCouponRepository.findPaymentCouponByIdPayment(paymentEntity.getIdPayment());

        // If the payment had a coupon applied we have to remove it
        if (paymentCouponEntity != null) {
            paymentCouponEntity.setEstaActivo("N");
            CouponCourseEntity couponCourseEntity = couponCourseRepository.findByCourseIdAndCouponId(
                    paymentEntity.getProductId(), paymentCouponEntity.getCoupon().getIdCoupon());
            couponCourseEntity.setPersonLimit(couponCourseEntity.getPersonLimit() + 1);

            paymentCouponRepository.save(paymentCouponEntity);
            couponCourseRepository.save(couponCourseEntity);
        }
        paymentEntity.setPaymentStatus(PaymentStatus.REVERSED);
        //TODO cancelar la matricula o informar al dueño del pago que el pago ha sido reversado para que realice la acción correspondiente
        paymentRepository.save(paymentEntity);
    }

}
