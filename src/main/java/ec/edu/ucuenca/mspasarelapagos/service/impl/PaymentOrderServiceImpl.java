package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Workbook;
import org.hibernate.engine.transaction.spi.JoinStatus;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentOrderMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.OrderTransactionException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreatePayentOrderDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.OnAppelPaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderCompleteDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderStatusDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderTransferPendingDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransferDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PersonIdentificationDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.RejectPaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransferEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.mspasarelapagos.repository.BannerRecordRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.BillDataRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentTransferRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PlataformPayRepository;
import ec.edu.ucuenca.mspasarelapagos.service.BannerService;
import ec.edu.ucuenca.mspasarelapagos.service.ExcelReportService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentOrderService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentTransferService;
import ec.edu.ucuenca.mspasarelapagos.service.PayphoneService;
import ec.edu.ucuenca.ucperson.models.NaturalPerson;
import ec.edu.ucuenca.ucperson.models.PersonIdentification;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.alfresco.AlfrescoCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.alfresco.dto.ResponseAlfrescoDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.ECBannerResDto;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.NewPersonCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.NaturalPersonBasicDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.NaturalPersonDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.payphone.dto.PayphoneConfirmationResDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.payphone.dto.PayphoneTransactionDTO;
import ec.edu.ucuenca.util.exception.UCuencaException;
import feign.FeignException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Fetch;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentOrderServiceImpl implements PaymentOrderService {
    private final PaymentOrderRepository paymentOrderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final PayphoneService payphoneService;
    private final PaymentTransferRepository paymentTransferRepository;
    private final BillDataRepository billDataRepository;
    private final AlfrescoCom alfrescoCom;
    private final NewPersonCom personCom;
    private final PlataformPayRepository plataformPayRepository;
    private final PaymentOrderMapper paymentOrderMapper;
    private final PaymentTransferService paymentTransferService;
    private final BannerService bannerService;
    private final BannerRecordRepository bannerRecordRepository;
    private final Map<String, ExcelReportService> reportServices;

    @PersistenceContext // Spring will inject the EntityManager
    private EntityManager entityManager;

    @Value("${code_file_alfresco}")
    private String code_file_alfresco;

    @Value("${intercomToken}")
    private String token;

    @Override
    @Transactional
    public PaymentOrderDto createPaymentOrder(CreatePayentOrderDTO paymentOrder) {
        return paymentOrderMapper.entityToDto(createPaymentOrderInternal(
                paymentRepository.findAllById(paymentOrder.getPaymentIds()),
                UUID.randomUUID().toString(),
                paymentOrder.getIdentification(),
                PaymentOrderStatus.PENDING,
                "Orden de pago creada por el sistema de pasarela de pagos",
                paymentOrder.getNotificationEmail()));
    }

    @Override
    @Transactional
    public PaymentOrderEntity createPaymentOrderPacificoBank(List<PaymentEntity> payments, String id,
            String identification, String notificationEmail) {
        return createPaymentOrderInternal(payments, id, identification, PaymentOrderStatus.COMPLETED,
                "Pago realizado por Pacifico Bank", notificationEmail);
    }

    private PaymentOrderEntity createPaymentOrderInternal(List<PaymentEntity> payments, String publicCode,
            String identification, PaymentOrderStatus status,
            String observation, String notificationEmail) {
        if (payments.isEmpty()) {
            throw new IllegalStateException("The payments list is empty.");
        }

        // Calcular el monto total de los pagos
        BigDecimal totalAmount = calculateTotalAmount(payments);

        // Obtener la fecha más antigua de los pagos
        LocalDateTime oldestDate = findOldestPaymentDate(payments)
                .orElseThrow(() -> new IllegalStateException("No valid payment date found in the payments list"));

        // Crear y configurar la entidad PaymentOrderEntity
        PaymentOrderEntity paymentOrderEntity = buildPaymentOrder(publicCode, identification, payments,
                totalAmount, oldestDate, status, observation, notificationEmail);

        // Guardar la orden de pago junto con los pagos (cascade si está configurado)
        paymentOrderEntity = paymentOrderRepository.save(paymentOrderEntity);

        // Asignar la orden de pago a cada PaymentEntity y evitar múltiples escrituras
        PaymentOrderEntity finalPaymentOrderEntity = paymentOrderEntity;
        payments.forEach(payment -> payment.setPaymentOrder(finalPaymentOrderEntity));
        List<PaymentEntity> linkedPayments = paymentRepository.saveAll(payments); // Guardar todos los payments en una
                                                                                  // sola operación
        paymentOrderEntity.setPayments(linkedPayments);

        return paymentOrderEntity;
    }

    private Optional<LocalDateTime> findOldestPaymentDate(List<PaymentEntity> payments) {
        return payments.stream()
                .map(PaymentEntity::getVigent)
                .filter(Objects::nonNull) // Filtrar fechas nulas
                .min(LocalDateTime::compareTo);
    }

    private BigDecimal calculateTotalAmount(List<PaymentEntity> payments) {
        return payments.stream()
                .map(PaymentEntity::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private PaymentOrderEntity buildPaymentOrder(String id, String identification, List<PaymentEntity> payments,
            BigDecimal totalAmount, LocalDateTime oldestDate,
            PaymentOrderStatus status, String observation,
            String notificationEmail) {
        PaymentOrderEntity paymentOrder = new PaymentOrderEntity();
        paymentOrder.setPublicCode(id);
        paymentOrder.setIdentification(identification);
        paymentOrder.setPayments(payments);
        paymentOrder.setTotalAmount(totalAmount);
        paymentOrder.setValidUntil(oldestDate);
        paymentOrder.setPaymentOrderStatus(status);
        paymentOrder.setObservation(observation);
        paymentOrder.setFechaCreacion(new Date());
        paymentOrder.setUsuarioCreacion("usuarioSinAuditoria");
        paymentOrder.setDateCompleted(LocalDateTime.now());
        paymentOrder.setNotificationEmail(notificationEmail);
        return paymentOrder;
    }

    @Override
    public PaymentOrderStatusDTO getStatusPaymentOrderByPublicCode(String publicCode) {
        return paymentOrderRepository.findByPublicCode(publicCode)
                .map(order -> new PaymentOrderStatusDTO(order.getPublicCode(), order.getPaymentOrderStatus()))
                .orElseThrow(
                        () -> new EntityNotFoundException("Payment Order not found with publicCode: " + publicCode));
    }

    @Override
    public PaymentOrderEntity getPaymentOrderByPublicCode(String paymentOrderId) {
        return paymentOrderRepository.findByPublicCode(paymentOrderId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Payment Order not found with publicCode: " + paymentOrderId));
    }

    @Override
    public PaymentOrderEntity getPaymentOrderById(Long paymentOrderId) {
        return paymentOrderRepository.findById(paymentOrderId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Payment Order not found with publicCode: " + paymentOrderId));
    }

    @Override
    public PaymentOrderDto getPaymentDtoOrderById(Long paymentOrderId) {
        return paymentOrderMapper.entityToDto(this.getPaymentOrderById(paymentOrderId));
    }

    @Override
    public PaymentOrderDto getPaymentDtoOrderByPublicCode(String paymentOrderCode) {
        return paymentOrderMapper.entityToDto(this.getPaymentOrderByPublicCode(paymentOrderCode));
    }

    private static final List<PaymentOrderStatus> CONTINUING_EDUCATION_STATUSES = List.of(
            PaymentOrderStatus.PENDING,
            PaymentOrderStatus.REVIEW,
            PaymentOrderStatus.ON_APPEAL,
            PaymentOrderStatus.APPEAL_UNDER_REVIEW);

    @Override
    public List<PaymentOrderDto> findPaymentOrderByContinuingEducation(String identification) {
        List<PaymentOrderEntity> paymentOrders = paymentOrderRepository.findAllWithPaymentsOnlyContinuingEducation(
                identification, CONTINUING_EDUCATION_STATUSES);
        return paymentOrderMapper.entitiesToDtos(paymentOrders);
    }

    @Override
    public PaymentOrderDto findPaymentOrderContinuingEducationByPaymentId(Long paymentId) {
        List<PaymentOrderEntity> paymentOrders = paymentOrderRepository.findByPaymentId(paymentId);

        if (paymentOrders.size() == 0)
            throw new PasarelaPagosException(
                    "NO ORDER WITH PAYMENT ID " + paymentId,
                    HttpStatus.NOT_FOUND);

        paymentOrders.sort(Comparator.comparing(PaymentOrderEntity::getFechaCreacion).reversed());
        PaymentOrderEntity order = paymentOrders.get(0);

        return paymentOrderMapper.entityToDto(order);
    }

    @Override
    @Transactional
    public PaymentOrderDto paymentOrderTransferPending(PaymentOrderTransferPendingDto dto,
            PaymentTransferDto paymentTransferdto) {
        PaymentOrderEntity paymentOrder = findPaymentOrderOrThrow(dto.getIdPaymentOrder());

        if (paymentOrder.getPaymentOrderStatus().equals(PaymentOrderStatus.APPEAL_UNDER_REVIEW)) {
            log.error("The payment order has already been sent for appeal and cannot be processed again.");
            throw new PasarelaPagosException(
                    "THE PAYMENT ORDER HAS ALREADY BEEN SENT FOR APPEAL AND CANNOT BE PROCESSED AGAIN.",
                    HttpStatus.BAD_REQUEST);
        }

        BillDataEntity billData = Optional.ofNullable(billDataRepository.findByIdPaymentOrder(dto.getIdPaymentOrder()))
                .orElseThrow(() -> {
                    log.error("Bill Data not found for Payment Order ID: {}", dto.getIdPaymentOrder());
                    return new EntityNotFoundException(
                            "Bill Data not found for Payment Order ID: " + dto.getIdPaymentOrder());
                });

        // Crear Payment Transfer
        PaymentTransferEntity paymentTransfer = paymentTransferService.createPaymentTransferEntity(paymentTransferdto);

        // Verificar si el estado ya es "REVIEW"
        if (!paymentOrder.getPaymentOrderStatus().equals(PaymentOrderStatus.REVIEW)) {
            actualizarEstadoYSubirImagen(paymentOrder, paymentTransfer, dto.getFileImage(), PaymentOrderStatus.REVIEW);
        }

        // Procesar pagos asociados al pedido
        if (paymentOrder.getPayments() != null && !paymentOrder.getPayments().isEmpty()) {
            procesarPagos(paymentOrder, billData);
        }

        return paymentOrderMapper.entityToDto(paymentOrder);
    }

    @Override
    public PaymentOrderDto changeTypePlataformPay(Long idPaymentOrder, Long idTypePlataformPay) {
        PlataformPayEntity plataformPayEntity = plataformPayReturn(idTypePlataformPay);
        PaymentOrderEntity paymentOrderEntity = findPaymentOrderOrThrow(idPaymentOrder);
        DatosSession datosSession = new DatosSession();
        paymentOrderEntity.setFechaActualizacion(new Date());
        paymentOrderEntity.setPlataformPay(plataformPayEntity);

        paymentOrderRepository.save(paymentOrderEntity);
        try {
            paymentOrderEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return paymentOrderMapper.entityToDto(paymentOrderEntity);
    }

    @Override
    public PaymentOrderDto completePayphonePaymentOrder(PayphoneTransactionDTO payphoneTransactionDTO,
            boolean sendEmails) {
        // NOTE: I really hope this abstraction doesn't blow up later but error handling
        // is supose to be handled through throwning errors.

        // The service takes care of throwing errors if the transaction is not confirmed
        PayphoneConfirmationResDTO confirmation = payphoneService.confirmTransaction(payphoneTransactionDTO);

        PaymentOrderCompleteDto completeDto = PaymentOrderCompleteDto.builder()
                .idPaymentOrder(payphoneTransactionDTO.getOrderId()).publicCode(payphoneTransactionDTO.getClientTxId())
                .build();

        // Similarly this should throw an error if something goes wrong
        return completePaymentOrder(completeDto, sendEmails);
    }

    @Override
    public PaymentOrderDto completePaymentOrder(PaymentOrderCompleteDto paymentCompleteDto, boolean sendEmails) {
        // find payment order
        PaymentOrderEntity paymentOrderEntity = findPaymentOrderOrThrow(paymentCompleteDto.getIdPaymentOrder());
        if (paymentOrderEntity.getPaymentOrderStatus().equals(PaymentOrderStatus.COMPLETED)) {
            log.error("ERROR, PAYMENT ORDER ALREADY COMPLETED ");
            // throw new PasarelaPagosException("ERROR, PAYMENT ORDER ALREADY COMPLETED ",
            // HttpStatus.BAD_REQUEST);
            throw new OrderTransactionException("PG_ALR_COM", "ERROR, PAYMENT ORDER ALREADY COMPLETED ",
                    "complete_payment", HttpStatus.BAD_REQUEST);
        }
        // find bill data
        BillDataEntity billDataEntity = billDataRepository.findByIdPaymentOrder(paymentCompleteDto.getIdPaymentOrder());
        if (billDataEntity == null) {
            log.error("ERROR, BILL DATA NOT FOUND ");
            // throw new PasarelaPagosException("ERROR, BILL DATA NOT FOUND ",
            // HttpStatus.NOT_FOUND);
            throw new OrderTransactionException("PG_BILL_404_ERR", "ERROR, BILL DATA NOT FOUND ",
                    "complete_payment", HttpStatus.BAD_REQUEST);
        }

        Date currentate = new Date();
        String user = obtenerUsuarioSesion();

        // Completar los pagos
        completePayments(paymentOrderEntity.getPayments(), paymentCompleteDto.getIdPaymentOrder(), sendEmails);
        paymentOrderEntity.setFechaActualizacion(currentate);
        paymentOrderEntity.setUsuarioActualizacion(user);
        paymentOrderEntity.setPaymentOrderStatus(PaymentOrderStatus.COMPLETED);
        paymentOrderRepository.save(paymentOrderEntity);

        cancelMatchingOrderds(paymentOrderEntity.getPayments().get(0).getProductId(),
                paymentOrderEntity.getIdentification());

        log.info("SUCCESS: PAYMENT COMPLETE " + paymentCompleteDto.getIdPaymentOrder() + " STARTING BANNER ENROLLMENT");

        // We have to save what happens with banner
        BannerRecordsEntity bannerRecord = BannerRecordsEntity.builder().billData(billDataEntity)
                .billDate(LocalDate.now())
                .build();
        bannerRecord.setFechaCreacion(currentate);
        bannerRecord.setUsuarioCreacion(user);
        bannerRecord = bannerRecordRepository.save(bannerRecord);

        ObjectMapper m = new ObjectMapper();
        try {

            // FIXME: Remember that at some point this will apply only for continuing
            // education

            // This will send the enrollment and save the body
            ECBannerResDto bannerRes = bannerService
                    .continuingEducationEnrollment(paymentOrderEntity.getIdPaymentOrder(), bannerRecord);

            // Read again from database since bannerRecord ref will not be preserved by the
            // service
            bannerRecord = bannerRecordRepository.findById(bannerRecord.getId()).orElse(null);
            bannerRecord.setEnrollmentResponse(m.convertValue(bannerRes, new TypeReference<Map<String, Object>>() {
            }));

            // The request might have http ok status but fail anyway. I hate that
            if (!bannerRes.getStatus().equals("Success")) {
                bannerRecord.setRequestStatus(HttpStatus.FAILED_DEPENDENCY.value());
                bannerRecord = bannerRecordRepository.save(bannerRecord);
                log.info("BANNER ENROLLMENT FAIL RES: " + m.writeValueAsString(bannerRes));
                // throw new PasarelaPagosException("ERROR, NOVA FEIGN ENROLLMENT FAILED",
                // HttpStatus.FAILED_DEPENDENCY);
                throw new OrderTransactionException("NOVA_ENR_ERR", "ERROR, NOVA FEIGN ENROLLMENT FAILED",
                        "nova_registration", HttpStatus.FAILED_DEPENDENCY);
            }

            // Otherwise the enrollment worked
            bannerRecord.setRequestStatus(HttpStatus.OK.value());
            bannerRecord.setBannerOrderNumber(new BigInteger(bannerRes.getPayOrder()));
            bannerRecord = bannerRecordRepository.save(bannerRecord);

            log.info("BANNER ENROLLMENT RES: " + m.writeValueAsString(bannerRes));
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

            log.info("NOVA_COM_ERR - ORDER ID: " + paymentCompleteDto.getIdPaymentOrder() + e.toString());
            // throw new PasarelaPagosException("ERROR, NOVA FEIGN ENROLLMENT FAILED",
            // HttpStatus.FAILED_DEPENDENCY);
            throw new OrderTransactionException("NOVA_COM_ERR", "ERROR, NOVA FEIGN ENROLLMENT FAILED",
                    "nova_registration", HttpStatus.FAILED_DEPENDENCY);
        } catch (

        JsonProcessingException e) {
            log.info("NOCA_JSON_ERR - ORDER ID: " + paymentCompleteDto.getIdPaymentOrder() + e.toString());
            throw new OrderTransactionException("NOVA_JSON_ERR", "ERROR, UNEXPECTED ENROLLMENT ERROR",
                    "nova_registration", HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (UCuencaException e) {
            log.info("UC_ERR - ORDER ID: " + paymentCompleteDto.getIdPaymentOrder() + e.toString());
            throw new OrderTransactionException("UC_ERR", "ERROR, UNEXPECTED UCUENCA ERROR",
                    "nova_registration", HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (OrderTransactionException e) {
            throw e;
        } catch (Exception e) {
            log.info("UNX_ERR - ORDER ID: " + paymentCompleteDto.getIdPaymentOrder() +
                    e.toString());
            throw new OrderTransactionException("UNX_ERR", "ERROR, UNEXPECTED ERROR",
                    "nova_registration", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return paymentOrderMapper.entityToDto(paymentOrderEntity);
    }

    @Transactional
    @Override
    public PaymentOrderDto rejectPaymentOrder(RejectPaymentOrderDto rejectPayment) {
        PaymentOrderEntity paymentOrderEntity = findPaymentOrderOrThrow(rejectPayment.getIdPaymentOrder());

        validatePaymentOrderStatus(paymentOrderEntity);
        updateAndRejectPaymentOrder(paymentOrderEntity, rejectPayment, paymentOrderEntity.getBillData().getEmail());

        return paymentOrderMapper.entityToDto(paymentOrderEntity);
    }

    @Transactional
    @Override
    public PaymentOrderDto cancelPaymentOrder(Long idPaymentOrder) {
        PaymentOrderEntity paymentOrderEntity = findPaymentOrderOrThrow(idPaymentOrder);

        paymentOrderEntity.setFechaActualizacion(new Date());
        paymentOrderEntity.setUsuarioActualizacion(obtenerUsuarioSesion());
        paymentOrderEntity.setPaymentOrderStatus(PaymentOrderStatus.CANCELED);
        paymentOrderRepository.save(paymentOrderEntity);

        // Cancelar los pagos en paralelo
        paymentOrderEntity.getPayments().parallelStream()
                .forEach(paymentEntity -> paymentService.cancelPaymentById(paymentEntity.getIdPayment()));

        return paymentOrderMapper.entityToDto(paymentOrderEntity);
    }

    @Override
    public List<PaymentOrderDto> listAllPaymentOrderByIdentification(String identification) {
        return paymentOrderMapper.entitiesToDtos(paymentOrderRepository.findByIdentification(identification));
    }

    @Override
    public List<PaymentOrderDto> listAllPaymentOrderByIdentificationAndStatus(String identification,
            PaymentOrderStatus status) {
        return paymentOrderMapper
                .entitiesToDtos(paymentOrderRepository.findByIdentificationAndStatus(identification, status));
    }

    @Override
    public List<PaymentOrderDto> listAllPaymentOrderByStatus(PaymentOrderStatus status) {
        return paymentOrderMapper.entitiesToDtos(paymentOrderRepository.findByStatus(status));
    }

    @Override
    public List<PaymentOrderDto> listAllPaymentOrderByDayRange(Date start, Date end) {
        Date startDate = this.getStartOfDay(start); // Start of today
        Date endDate = this.getEndOfDay(end); // Start of today
        List<PaymentOrderEntity> orders = new ArrayList<>();
        try {
            orders = paymentOrderRepository.findByDateRange(startDate, endDate);
        } catch (Exception e) {
            System.out.println(e);
        }
        return paymentOrderMapper.entitiesToDtos(orders);
    }

    @Override
    public List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndStatus(Date start, Date end,
            List<PaymentOrderStatus> status, Long originId) {

        Date startDate = this.getStartOfDay(start); // Start of today
        Date endDate = this.getEndOfDay(end); // Start of today
        List<String> statusString = status.stream().map(Enum::name).toList();

        List<PaymentOrderEntity> orders;
        if (originId != null)
            orders = paymentOrderRepository.findByDateRangeAndStatusWithOrigin(startDate, endDate, statusString,
                    originId);
        else
            orders = paymentOrderRepository.findByDateRangeAndStatus(startDate, endDate, statusString);

        return paymentOrderMapper
                .entitiesToDtos(orders);
    }

    @Override
    public List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndIdentification(Date start, Date end,
            String identification) {
        return paymentOrderMapper
                .entitiesToDtos(paymentOrderRepository.findByDateRangeAndIdentification(start, end, identification));
    }

    @Override
    public List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndIdentificationAndStatus(Date start,
            Date end, String identification, PaymentOrderStatus status) {
        return paymentOrderMapper.entitiesToDtos(
                paymentOrderRepository.findByDateRangeIdentificationAndStatus(start, end, identification, status));
    }

    @Override
    public List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndStatusAndTypePlataformPay(Date start,
            Date end, PaymentOrderStatus status, Long idTypePlataformPay) {
        return paymentOrderMapper.entitiesToDtos(
                paymentOrderRepository.findByDateRangeStatusAndPlataformPay(start, end, status, idTypePlataformPay));
    }

    @Override
    public List<PaymentOrderDto> listAllPaymentOrderByDayRangeAndIdentificationAndStatusAndTypePlataformPay(
            Date start, Date end, String identification, PaymentOrderStatus status,
            Long idTypePlataformPay) {
        return paymentOrderMapper
                .entitiesToDtos(paymentOrderRepository.findByDateRangeIdentificationStatusAndPlataformPay(start, end,
                        identification, status, idTypePlataformPay));
    }

    @Override
    public PaymentOrderDto onAppelPaymentOrder(OnAppelPaymentOrderDto onAppelPaymentOrderDto) {
        PaymentOrderEntity paymentOrderEntity = findPaymentOrderOrThrow(onAppelPaymentOrderDto.getIdPaymentOrder());
        if (paymentOrderEntity.getPaymentOrderStatus().equals(PaymentOrderStatus.APPEAL_UNDER_REVIEW)) {
            log.error("The payment order has already been sent for appeal and cannot be processed again.");
            throw new PasarelaPagosException(
                    "THE PAYMENT ORDER HAS ALREADY BEEN SENT FOR APPEAL AND CANNOT BE PROCESSED AGAIN.",
                    HttpStatus.BAD_REQUEST);
        }
        paymentOrderEntity.setFechaActualizacion(new Date());
        paymentOrderEntity.setUsuarioActualizacion(obtenerUsuarioSesion());
        paymentOrderEntity.setPaymentOrderStatus(PaymentOrderStatus.ON_APPEAL);
        paymentOrderEntity.setValidUntil(LocalDateTime.now().plusHours(24));
        // pasar a estado de apelacion los pagos
        paymentOrderEntity.getPayments().forEach(payment -> {
            paymentService.onAppelPayment(payment, onAppelPaymentOrderDto.getObservation(), obtenerUsuarioSesion(),
                    paymentOrderEntity.getBillData().getEmail());
        });
        paymentOrderRepository.save(paymentOrderEntity);
        return paymentOrderMapper.entityToDto(paymentOrderEntity);
    }

    @Override
    public PaymentOrderDto setAppealUnderReview(Long idPaymentOrder, MultipartFile fileImage) {
        PaymentOrderEntity paymentOrderEntity = findPaymentOrderOrThrow(idPaymentOrder);
        if (!paymentOrderEntity.getPaymentOrderStatus().equals(PaymentOrderStatus.ON_APPEAL)) {
            log.error("ERROR, PAYMENT ORDER NOT IN APPEAL");
            throw new PasarelaPagosException("ERROR, PAYMENT ORDER NOT IN APPEAL", HttpStatus.BAD_REQUEST);
        }
        paymentOrderEntity.setFechaActualizacion(new Date());
        paymentOrderEntity.setUsuarioActualizacion(obtenerUsuarioSesion());
        paymentOrderEntity.setPaymentOrderStatus(PaymentOrderStatus.APPEAL_UNDER_REVIEW);
        PaymentTransferEntity paymentTransfer = paymentTransferRepository
                .findByPaymentOrder(paymentOrderEntity)
                .orElseThrow(() -> new PasarelaPagosException("Payment transfer not found for the given payment order",
                        HttpStatus.NOT_FOUND));
        actualizarEstadoYSubirImagen(paymentOrderEntity, paymentTransfer, fileImage,
                PaymentOrderStatus.APPEAL_UNDER_REVIEW);
        for (PaymentEntity payment : paymentOrderEntity.getPayments()) {
            paymentService.setAppealUnderReview(payment, obtenerUsuarioSesion(),
                    paymentOrderEntity.getBillData().getEmail(), paymentOrderEntity.getBillData().getFirstName() + " "
                            + paymentOrderEntity.getBillData().getLastName());
        }
        paymentOrderRepository.save(paymentOrderEntity);
        return paymentOrderMapper.entityToDto(paymentOrderEntity);
    }

    @Override
    public byte[] generateExcelReport(List<String> paymentStatus,
            Long idPlatform,
            Date startDate,
            Date endDate,
            Long originId,
            String type,
            boolean includeJSON) throws IOException {

        System.out.println(reportServices.keySet());
        if (!reportServices.containsKey(type + "ReportService")) {
            throw new PasarelaPagosException("ERROR: Report type " + type + " not supported", HttpStatus.BAD_REQUEST);
        }

        ExcelReportService reportService = reportServices.get(type + "ReportService");

        List<PaymentOrderStatus> statusString = new ArrayList<>();
        if (paymentStatus != null)
            // statusString = paymentStatus.stream().map(Enum::name).toList();
            statusString = paymentStatus.stream().map(PaymentOrderStatus::valueOf).toList();

        // Fetch filtered data from the database
        List<PaymentOrderEntity> orders = findFilteredPayments(statusString, idPlatform, startDate, endDate, originId);

        // Yes, we do 2 API calls, it was faster and easier at the time, we'll see if
        // that holds up in the long run
        List<String> personIdentifications = orders.stream().map(PaymentOrderEntity::getIdentification).distinct()
                .toList();
        var basicBatchDTOList = personCom.findByIdentificationsBasicDTO(token, personIdentifications);
        List<Long> personIdList = basicBatchDTOList.stream().map(NaturalPersonBasicDTO::getNaturalPersonId).toList();
        List<NaturalPersonDTO> persons = personCom.findByIds(token, personIdList);

        Map<String, NaturalPersonDTO> personsMap = new HashMap<>();

        for (NaturalPersonDTO naturalPerson : persons) {
            String identification = naturalPerson.getPerson()
                    .getPersonIdentifications().stream()
                    .filter((person) -> {
                        return person.isMain();
                    })
                    .findFirst().get().getIdentification();
            personsMap.put(identification, naturalPerson);
        }

        // // Fetch external data for all rows concurrently
        // List<CompletableFuture<NaturalPersonDTO>> futures = orders.stream()
        // .map(order -> fetchExternalDataAsync(order.getIdentification()))
        // .collect(Collectors.toList());

        // // Wait for all futures to complete
        // CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        // // Extract results
        // List<NaturalPersonDTO> persons = futures.stream()
        // .map(CompletableFuture::join) // Safe to call join() since all are complete
        // .collect(Collectors.toList());

        // Create the Excel workbook and sheet
        Workbook workbook = reportService.generateReport(orders, personsMap, includeJSON);

        // Write the output to a byte array
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();

    }

    public List<PaymentOrderEntity> findFilteredPayments(
            List<PaymentOrderStatus> paymentStatus,
            Long idPlatform,
            Date startDate,
            Date endDate,
            Long originId) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<PaymentOrderEntity> query = cb.createQuery(PaymentOrderEntity.class);
        Root<PaymentOrderEntity> root = query.from(PaymentOrderEntity.class);

        // tell Hibernate to fetch payments eagerly
        Fetch<PaymentOrderEntity, BillDataEntity> billFetch = root.fetch("billData", JoinType.LEFT);
        Fetch<PaymentOrderEntity, PaymentEntity> paymentsFetch = root.fetch("payments", JoinType.LEFT);
        Fetch<PaymentEntity, PaymentCouponEntity> paymentCouponFetch = paymentsFetch.fetch("couponPayment",
                JoinType.LEFT);
        Fetch<PaymentCouponEntity, CouponEntity> couponFetch = paymentCouponFetch.fetch("coupon", JoinType.LEFT);

        couponFetch.fetch("typeCoupon", JoinType.LEFT);
        billFetch.fetch("bannerRecord", JoinType.LEFT);
        // TODO: this will change once migrate from configs to virtual keys
        paymentsFetch.fetch("configs", JoinType.LEFT);

        List<Predicate> predicates = new ArrayList<>();

        // Date range (always applied)
        predicates.add(cb.between(root.get("fechaCreacion"), startDate, endDate));

        // Apply platform filter if idPlatform is not null
        if (idPlatform != null) {
            predicates.add(cb.equal(root.get("plataformPay").get("idPlataformPay"), idPlatform));
        }

        // Apply status filter only if paymentStatus is not empty
        if (paymentStatus != null && !paymentStatus.isEmpty()) {
            predicates.add(root.get("paymentOrderStatus").in(paymentStatus));
        }

        // Apply originId filter if not null (assuming a join is needed)
        if (originId != null) {
            Join<PaymentOrderEntity, PaymentEntity> paymentJoin = root.join("payments");
            predicates.add(cb.equal(paymentJoin.get("origin").get("idOrigin"), originId));
            predicates.add(cb.equal(paymentJoin.get("estaActivo"), "S"));
        }

        query.where(predicates.toArray(new Predicate[0]));
        return entityManager.createQuery(query).getResultList();
    }

    private PaymentOrderEntity findPaymentOrderOrThrow(Long idPaymentOrder) {
        return paymentOrderRepository.findById(idPaymentOrder)
                .orElseThrow(() -> {
                    log.error("ERROR, PAYMENT ORDER NOT FOUND");
                    return new PasarelaPagosException("ERROR, PAYMENT ORDER NOT FOUND", HttpStatus.NOT_FOUND);
                });
    }

    private void validatePaymentOrderStatus(PaymentOrderEntity paymentOrderEntity) {
        // if
        // (paymentOrderEntity.getPaymentOrderStatus().equals(PaymentOrderStatus.REVIEW))
        // {
        // log.error("ERROR, PAYMENT ORDER ALREADY IN REVIEW");
        // throw new PasarelaPagosException("ERROR, PAYMENT ORDER ALREADY IN REVIEW",
        // HttpStatus.BAD_REQUEST);
        // }

        if (paymentOrderEntity.getPaymentOrderStatus().equals(PaymentOrderStatus.COMPLETED)) {
            log.error("ERROR, PAYMENT ORDER IS COMPLETED");
            throw new PasarelaPagosException("ERROR, PAYMENT ORDER IS COMPLETED", HttpStatus.BAD_REQUEST);
        }

        if (paymentOrderEntity.getPaymentOrderStatus().equals(PaymentOrderStatus.CANCELED)) {
            log.error("ERROR, PAYMENT ORDER IS CANCELED");
            throw new PasarelaPagosException("ERROR, PAYMENT ORDER IS CANCELED", HttpStatus.BAD_REQUEST);
        }

    }

    private void updateAndRejectPaymentOrder(PaymentOrderEntity paymentOrderEntity, RejectPaymentOrderDto rejectPayment,
            String email) {
        paymentOrderEntity.setFechaActualizacion(new Date());
        paymentOrderEntity.setUsuarioActualizacion(obtenerUsuarioSesion());
        paymentOrderEntity.setPaymentOrderStatus(PaymentOrderStatus.REJECTED);
        paymentOrderRepository.save(paymentOrderEntity);

        for (PaymentEntity paymentEntity : paymentOrderEntity.getPayments()) {
            paymentService.rejectPayment(paymentEntity, rejectPayment.getObservation(), obtenerUsuarioSesion(), email);
        }
    }

    private void completePayments(List<PaymentEntity> payments, Long orderId, boolean sendEmails) {
        payments.forEach(payment -> {
            try {
                paymentService.completePayment(payment, orderId, sendEmails);
            } catch (Exception e) {
                log.error("Error completing payment with ID: {}", payment.getIdPayment(), e);
                throw new PasarelaPagosException(
                        "Error completing payment with ID: " + payment.getPublicCode(),
                        HttpStatus.INTERNAL_SERVER_ERROR);
            }
        });
    }

    private void cancelMatchingOrderds(String productId, String identification) {

        List<PaymentOrderEntity> orders = this.paymentOrderRepository
                .findByIdentificationAndProductIdAndStatus(identification, productId, PaymentOrderStatus.PENDING);
        orders.forEach(paymentOrderEntity -> {
            try {
                paymentOrderEntity.setFechaActualizacion(new Date());
                paymentOrderEntity.setUsuarioActualizacion(obtenerUsuarioSesion());
                paymentOrderEntity.setPaymentOrderStatus(PaymentOrderStatus.CANCELED);
                paymentOrderRepository.save(paymentOrderEntity);
            } catch (Exception e) {
                log.error("Error completing payment with ID: {}", paymentOrderEntity.getIdPaymentOrder(), e);
                throw new PasarelaPagosException(
                        "Error completing payment with ID: " + paymentOrderEntity.getIdPaymentOrder(),
                        HttpStatus.INTERNAL_SERVER_ERROR);
            }
        });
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
     * Método auxiliar para actualizar el estado del pago y subir la imagen a
     * Alfresco.
     */
    private void actualizarEstadoYSubirImagen(PaymentOrderEntity paymentOrder, PaymentTransferEntity paymentTransfer,
            MultipartFile file, PaymentOrderStatus status) {
        try {
            JSONObject jsonToSend = new JSONObject();
            jsonToSend.put("codigoCarpetaPadre", code_file_alfresco);
            jsonToSend.put("nombreCarpetaHijo", paymentOrder.getIdentification());

            MultipartFile multipartFile = file;
            ResponseAlfrescoDTO responseAlfrescoDto = alfrescoCom.uploadImage(multipartFile, jsonToSend.toString());

            // Actualizar datos en la orden de pago
            paymentOrder.setFechaActualizacion(new Date());
            paymentOrder.setUsuarioActualizacion(obtenerUsuarioSesion());

            // Asociar imagen y cambiar estado
            paymentTransfer.setImageId(responseAlfrescoDto.getId());
            paymentTransferRepository.save(paymentTransfer);
            paymentOrder.setPaymentOrderStatus(status);
        } catch (Exception e) {
            log.error("Error al actualizar estado y subir imagen: {}", e.getMessage(), e);
            throw new RuntimeException("Error al actualizar estado y subir imagen", e);
        }
    }

    /**
     * Método auxiliar para procesar pagos de la orden.
     */
    private void procesarPagos(PaymentOrderEntity paymentOrder, BillDataEntity billData) {
        for (PaymentEntity payment : paymentOrder.getPayments()) {
            paymentService.TransferPaymentPending(
                    payment,
                    billData.getEmail(),
                    billData.getFirstName() + " " + billData.getLastName());
        }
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

    private Date getStartOfDay(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDateTime startOfDay = localDate.atStartOfDay();
        return Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
    }

    public Date getEndOfDay(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDateTime endOfDay = localDate.atTime(23, 59, 59, 999_999_999); // Max nanoseconds
        return Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());
    }

    @Async
    public CompletableFuture<NaturalPersonDTO> fetchExternalDataAsync(String identification) {
        try {
            NaturalPersonDTO personData = personCom.searchNaturalPersonByIdentification(identification, token);
            return CompletableFuture.completedFuture(personData);
        } catch (Exception e) {
            // If the request fails, return an empty string
            return CompletableFuture.completedFuture(null);
        }
    }

    @Async
    public CompletableFuture<List<NaturalPersonBasicDTO>> fetchBasicDTOBatch(List<String> identificationList) {
        try {
            List<NaturalPersonBasicDTO> personData = personCom.findByIdentificationsBasicDTO(token, identificationList);
            return CompletableFuture.completedFuture(personData);
        } catch (Exception e) {
            // If the request fails, return an empty string
            return CompletableFuture.completedFuture(null);
        }
    }

    @Async
    public CompletableFuture<List<NaturalPersonDTO>> fetchNaturalPersonBatch(List<Long> personIdList) {
        try {
            List<NaturalPersonDTO> personData = personCom.findByIds(token, personIdList);
            return CompletableFuture.completedFuture(personData);
        } catch (Exception e) {
            // If the request fails, return an empty string
            return CompletableFuture.completedFuture(null);
        }
    }

    public PaymentOrderDto updatePublicCode(Long idPaymentOrder, String publicCode) {

        var order = paymentOrderRepository.findByPaymentOrderId(idPaymentOrder)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Payment Order not found with id: " + idPaymentOrder));

        if (LocalDateTime.now().isAfter(order.getValidUntil())) {
            throw new PasarelaPagosException("ORDER EXPIRED",
                    HttpStatus.BAD_REQUEST);
        }

        order.setPublicCode(publicCode);
        order = paymentOrderRepository.save(order);

        return paymentOrderMapper.entityToDto(order);
    }

}
