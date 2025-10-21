package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MicroserviceCommunicationException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

// import ec.edu.ucuenca.mspasarelapagos.comunication.UsersCom;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.NoPendingPaymentsException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PersonNotFoundException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PendingPaymentsDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDataInformationDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PersonDataInformationDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreatePaymentOrderPacificoBankDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderCompleteDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderStatusDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ClientSessionEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.IdentificationTypeDTO;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PacificoBankService;
import ec.edu.ucuenca.mspasarelapagos.service.BillDataService;
import ec.edu.ucuenca.mspasarelapagos.service.ClientSessionService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentOrderService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import ec.edu.ucuenca.mspasarelapagos.service.SendEmailService;
import ec.edu.ucuenca.mspasarelapagos.service.PersonService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.NewPersonCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.AcademicDataDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.BannerDataInformationDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.NaturalPersonDetailDTO;
import ec.edu.ucuenca.util.exception.UCuencaException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class PacificoBankServiceImpl implements PacificoBankService {

    private final NewPersonCom personCom;
    private final PaymentService paymentService;
    private final ClientSessionService clientSessionService;
    private final PaymentOrderService paymentOrderService;
    private final PaymentOrderRepository paymentOrderRepository;
    private final SendEmailService sendEmailService;
    private final BillDataService billDataService;
    private final PersonService personService;

    @Value("${intercomToken}")
    private String token;

    @Value("${tokenUsersMicroservice}")
    private String tokenUsersMicroservice;

    private static final HttpStatus EXPIRED_SESSION_STATUS = HttpStatus.BAD_REQUEST;
    private static final String EXPIRED_SESSION_MSG = "La sesión ha expirado. Por favor, obtenga una nueva sesión para realizar el pago.";

    @Override
    public PendingPaymentsDTO getPendingPayments(String identification, IdentificationTypeDTO type) {
        if (type == null) {
            throw new IllegalArgumentException("IdentificationType cannot be null");
        }

        List<PaymentDataInformationDTO> payments = getPendingPaymentsByType(identification, type);
        PersonDataInformationDTO personData = getPersonDataSafe(identification, type);

        if (payments.isEmpty()) {
            throw new NoPendingPaymentsException("No pending payments found for the given identification");
        }

        payments.sort(Comparator.comparing(PaymentDataInformationDTO::getMaxPaymentDate));

        UUID sessionId = UUID.randomUUID();
        List<String> pendingIds = payments.stream().map(PaymentDataInformationDTO::getPaymentId).toList();

        clientSessionService.createSession(sessionId.toString(), pendingIds);

        return new PendingPaymentsDTO(sessionId.toString(), personData, payments);
    }

    @Override
    @Transactional
    public PaymentOrderStatusDTO payPendingPayments(CreatePaymentOrderPacificoBankDTO dto) throws UCuencaException {
        ClientSessionEntity session = clientSessionService.isSessionValid(dto.getSessionId());
        validateSessionNotExpired(session);

        validatePaymentIds(session, dto.getPaymentIds());
        var payments = paymentService.findPaymentsByPublicCode(dto.getPaymentIds());

        checkPaymentsNotAlreadyPaid(payments);

        NaturalPersonDetailDTO personDetail = personCom
                .searchNaturalPersonDetailByIdentification(dto.getIdentification(), token);

        var paymentOrder = createOrderFromPayments(payments, session.getIdClientSession(), dto.getIdentification(),
                personDetail.getEmail());

        createBillData(personDetail, paymentOrder);

        paymentOrderService.changeTypePlataformPay(paymentOrder.getIdPaymentOrder(), 4L);

        paymentOrderService.completePaymentOrder(PaymentOrderCompleteDto.builder()
                .idPaymentOrder(paymentOrder.getIdPaymentOrder())
                .publicCode(paymentOrder.getPublicCode())
                .build(), true);

        return new PaymentOrderStatusDTO(paymentOrder.getPublicCode(), paymentOrder.getPaymentOrderStatus());
    }

    @Override
    public PaymentOrderStatusDTO getPaymentOrderStatus(String paymentOrderId) {
        return paymentOrderService.getStatusPaymentOrderByPublicCode(paymentOrderId);
    }

    @Override
    @Transactional
    public PaymentOrderStatusDTO reversePaymentOrder(String paymentOrderId, String observation) {
        PaymentOrderEntity paymentOrder = paymentOrderService.getPaymentOrderByPublicCode(paymentOrderId);

        validateReversalAllowed(paymentOrder);

        paymentOrder.getPayments().forEach(payment -> reversePaymentSafely(paymentOrderId, payment));

        notifyReversal(paymentOrder, observation);

        paymentOrder.setPaymentOrderStatus(PaymentOrderStatus.REVERSED);
        paymentOrder.setFechaActualizacion(new Date());
        paymentOrder.setUsuarioCreacion("BANCO PACÍFICO");
        paymentOrderRepository.save(paymentOrder);

        log.info("La orden de pago con ID '{}' ha sido reversada exitosamente.", paymentOrderId);

        return new PaymentOrderStatusDTO(paymentOrder.getPublicCode(), paymentOrder.getPaymentOrderStatus());
    }

    private void validateSessionNotExpired(ClientSessionEntity session) {
        if (session.getCreateDate().plusHours(1).isBefore(LocalDateTime.now())) {
            throw new PasarelaPagosException(EXPIRED_SESSION_MSG, EXPIRED_SESSION_STATUS);
        }
    }

    private void validatePaymentIds(ClientSessionEntity session, List<String> paymentIds) {
        if (!new HashSet<>(session.getPendingIdPayments()).containsAll(paymentIds)) {
            throw new IllegalArgumentException("Selected pending payments do not belong to the session");
        }
    }

    private void checkPaymentsNotAlreadyPaid(List<PaymentEntity> payments) {
        payments.stream()
                .filter(p -> Objects.equals(p.getPaymentStatus(), PaymentStatus.COMPLETED))
                .findFirst()
                .ifPresent(p -> {
                    throw new PasarelaPagosException(
                            "Uno o más pagos ya están completados. PublicCode: " + p.getPublicCode(),
                            HttpStatus.BAD_REQUEST);
                });
    }

    private void validateReversalAllowed(PaymentOrderEntity order) {
        if (order.getPaymentOrderStatus() != PaymentOrderStatus.COMPLETED) {
            throw new PasarelaPagosException(
                    "La orden de pago no puede ser reversada porque no está en estado COMPLETED.",
                    HttpStatus.BAD_REQUEST);
        }
        if (order.getDateCompleted().plusHours(48).isBefore(LocalDateTime.now())) {
            throw new PasarelaPagosException(
                    "La orden de pago no puede ser reversada porque han pasado más de 48 horas desde su finalización.",
                    HttpStatus.BAD_REQUEST);
        }
    }

    private void reversePaymentSafely(String orderId, PaymentEntity payment) {
        try {
            paymentService.reversePaymentByID(payment.getPublicCode());
        } catch (Exception e) {
            log.error("Error al reversar el pago con ID '{}' en la orden '{}'", payment.getPublicCode(), orderId, e);
            throw new PasarelaPagosException("Error al reversar el pago con ID: " + payment.getPublicCode(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void notifyReversal(PaymentOrderEntity order, String observation) {
        NaturalPersonDetailDTO person = personCom
                .searchNaturalPersonDetailByIdentification(order.getPayments().get(0).getIdentification(), token);

        sendEmailService.sendEmailReversed(
                person.getNames(),
                List.of(person.getEmail()),
                PaymentStatus.REVERSED,
                order.getTotalAmount(),
                "Banco del Pacífico",
                order.getPayments().get(0).getProductName(),
                order.getPayments().get(0).getIdPayment(),
                order.getIdentification(),
                order.getFechaCreacion().toInstant().atZone(ZoneId.systemDefault()).toLocalDate(),
                order.getPayments().get(0).getProductId(),
                observation);
    }

    private void createBillData(NaturalPersonDetailDTO person, PaymentOrderEntity order) {
        BillDataCreateDto bill = new BillDataCreateDto();
        bill.setIdentificationTypeId(Long.valueOf(person.getIdentificationTypeId()));
        bill.setIdentifierDocument(person.getIdentification());
        bill.setFirstName(person.getFirstName());
        bill.setLastName(person.getFirstLastName());
        bill.setAddress(person.getMainAddressLine());
        bill.setPhoneNumber(person.getPhoneNumber());
        bill.setEmail(person.getEmail());
        bill.setPaymentOrderId(order.getIdPaymentOrder());

        billDataService.createBillData(bill);
    }

    private PaymentOrderEntity createOrderFromPayments(List<PaymentEntity> payments, String sessionId,
            String identification, String email) {
        return paymentOrderService.createPaymentOrderPacificoBank(payments, sessionId, identification, email);
    }

    private PersonDataInformationDTO getPersonDataSafe(String identification, IdentificationTypeDTO type) {
        try {
            return personService.getPersonDataInformation(identification, type);
        } catch (Exception e) {
            handleMicroserviceException(e, identification, "getPersonDataSafe");
            return null; // unreachable
        }
    }

    private List<PaymentDataInformationDTO> getPendingPaymentsByType(String identification,
            IdentificationTypeDTO type) {
        return switch (type) {
            case IDENTIFICACION -> getByIdentification(identification);
            case BANNER_ID -> getByBannerId(identification);
        };
    }

    private List<PaymentDataInformationDTO> getByIdentification(String identification) {
        try {
            AcademicDataDTO academicData = personCom.findByIdentificationAcademicDataDTO(identification, token);
            if (academicData.getBannerId() == null || academicData.getBannerId().isEmpty()) {
                throw new PersonNotFoundException("Person not found for identification: " + identification);
            }

            paymentService.createPaymentsPendingByIdentificationByNova(academicData.getBannerId(), identification);
            return paymentService.listAllPaymentsPendingByIdentification(identification);

        } catch (Exception e) {
            handleMicroserviceException(e, identification, "getByIdentification");
            return List.of();
        }
    }

    private List<PaymentDataInformationDTO> getByBannerId(String identification) {
        try {
            BannerDataInformationDTO bannerData = personCom.searchNaturalPersonByBannerId(identification, token);
            if (bannerData == null || bannerData.getIdentification() == null
                    || bannerData.getIdentification().isEmpty()) {
                throw new PersonNotFoundException(
                        "Person not found or incomplete data for banner ID: " + identification);
            }

            paymentService.createPaymentsPendingByIdentificationByNova(identification, bannerData.getIdentification());
            return paymentService.listAllPaymentsPendingByIdentification(bannerData.getIdentification());

        } catch (Exception e) {
            handleMicroserviceException(e, identification, "getByBannerId");
            return List.of();
        }
    }

    private void handleMicroserviceException(Exception e, String identification, String context) {
        String body = e.getMessage() != null ? e.getMessage() : "";

        if (e instanceof feign.FeignException feignEx) {
            body = feignEx.contentUTF8();
            int status = feignEx.status();
            if (status == 400 || status == 404 || body.contains("no se encuentra la persona")) {
                throw new PersonNotFoundException("Person not found for identification: " + identification);
            }
            throw new MicroserviceCommunicationException(
                    String.format("Error communicating with external microservice in %s for '%s': HTTP %d - %s",
                            context, identification, status, body),
                    HttpStatus.SERVICE_UNAVAILABLE);
        }

        if (e.getClass().getSimpleName().equals("BadRequestException") || body.contains("no se encuentra la persona")) {
            throw new PersonNotFoundException("Person not found for identification: " + identification);
        }

        throw new MicroserviceCommunicationException(
                String.format("Unexpected error calling external microservice in %s for '%s': %s", context,
                        identification, body),
                HttpStatus.SERVICE_UNAVAILABLE);
    }
}
