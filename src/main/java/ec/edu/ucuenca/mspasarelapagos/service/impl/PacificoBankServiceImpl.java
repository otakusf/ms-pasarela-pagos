package ec.edu.ucuenca.mspasarelapagos.service.impl;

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

import ec.edu.ucuenca.mspasarelapagos.comunication.UsersCom;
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
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.BannerDataInformationDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.NaturalPersonDetailDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.users.UsersCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.users.dto.UsersDataDTO;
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
    private final UsersCom usersCom;

    @Value("${intercomToken}")
    private String token;
    @Value("${tokenUsersMicroservice}")
    private String tokenUsersMicroservice;

    @Override
    public PendingPaymentsDTO getPendingPayments(String identification, IdentificationTypeDTO type) {
        // Validación temprana del tipo de identificación
        if (type == null) {
            throw new IllegalArgumentException("IdentificationType cannot be null");
        }

        // Obtener pagos pendientes según el tipo de identificación
        List<PaymentDataInformationDTO> payments = getPendingPaymentsByType(identification, type);

        // Obtener información de la persona
        PersonDataInformationDTO personDataInformation = personService.getPersonDataInformation(identification, type);

        // Si no hay pagos pendientes, lanzar una excepción
        if (payments.isEmpty()) {
            throw new NoPendingPaymentsException("No pending payments found for the given identification");
        }

        // Ordenar los pagos pendientes por fecha (más antiguos primero)
        payments.sort(Comparator.comparing(PaymentDataInformationDTO::getMaxPaymentDate));

        // ID de sesión
        UUID sessionId = UUID.randomUUID();

        // Sacar los id de los pagos pendientes de la lista
        List<String> pendingIdPayments = payments.stream()
                .map(PaymentDataInformationDTO::getPaymentId)
                .toList();

        // Guardar la sesión en la base de datos
        clientSessionService.createSession(sessionId.toString(), pendingIdPayments);

        // Retornar el DTO con la información
        return new PendingPaymentsDTO(sessionId.toString(), personDataInformation, payments);
    }

    @Override
    @Transactional
    public PaymentOrderStatusDTO payPendingPayments(CreatePaymentOrderPacificoBankDTO paymentOrderDTO)
            throws UCuencaException {
        // Validar la sesión del cliente
        var clientSession = clientSessionService.isSessionValid(paymentOrderDTO.getSessionId());

        // Verificar que la sesión no tenga más de 1 hora
        LocalDateTime ahora = LocalDateTime.now();
        if (clientSession.getCreateDate().plusHours(1).isBefore(ahora)) {
            throw new PasarelaPagosException(
                    "La sesión ha expirado. Por favor, obtenga una nueva sesión para realizar el pago.",
                    HttpStatus.BAD_REQUEST
            );
        }

        // Validar los IDs de pago
        validatePaymentIds(clientSession, paymentOrderDTO.getPaymentIds());

        // Obtener los pagos correspondientes
        var payments = paymentService.findPaymentsByPublicCode(paymentOrderDTO.getPaymentIds());

        // Verificar si alguno ya está pagado
        payments.stream()
                .filter(p -> p.getPaymentStatus() != null)
                .filter(p -> p.getPaymentStatus().name().equals("COMPLETED"))
                .findFirst()
                .ifPresent(p -> {
                    throw new PasarelaPagosException(
                            "Uno o más pagos ya están completados. PublicCode: " + p.getPublicCode(),
                            HttpStatus.BAD_REQUEST);
                });

        // Obtener detalles de la persona
        NaturalPersonDetailDTO personDetailDTO = personCom
                .searchNaturalPersonDetailByIdentification(paymentOrderDTO.getIdentification(), token);

        // Crear la orden de pago
        var paymentOrderEntity = createOrderFromPayments(
                payments,
                clientSession.getIdClientSession(),
                paymentOrderDTO.getIdentification(),
                personDetailDTO.getEmail());

        // Crear los datos de la factura
        createBillData(personDetailDTO, paymentOrderEntity);

        // Cambiar la plataforma de pago en la orden
        paymentOrderService.changeTypePlataformPay(
                paymentOrderEntity.getIdPaymentOrder(),
                4L);

        // Completar la orden de pago
        PaymentOrderCompleteDto completeDto = PaymentOrderCompleteDto.builder()
                .idPaymentOrder(paymentOrderEntity.getIdPaymentOrder())
                .publicCode(paymentOrderEntity.getPublicCode())
                .build();

        paymentOrderService.completePaymentOrder(completeDto);

        // Retornar el estado de la orden
        return new PaymentOrderStatusDTO(
                paymentOrderEntity.getPublicCode(),
                paymentOrderEntity.getPaymentOrderStatus());
    }

    @Override
    public PaymentOrderStatusDTO getPaymentOrderStatus(String paymentOrderId) {
        return paymentOrderService.getStatusPaymentOrderByPublicCode(paymentOrderId);
    }

    @Override
    @Transactional
    public PaymentOrderStatusDTO reversePaymentOrder(String paymentOrderId, String observation) {
        // Obtener la orden de pago
        PaymentOrderEntity paymentOrder = paymentOrderService.getPaymentOrderByPublicCode(paymentOrderId);

        // Validar que la orden esté en estado COMPLETED antes de permitir la reversión
        if (paymentOrder.getPaymentOrderStatus() != PaymentOrderStatus.COMPLETED) {
            throw new PasarelaPagosException(
                    String.format(
                            "La orden de pago con ID '%s' no puede ser reversada porque su estado actual es '%s'. El estado requerido es 'COMPLETED'.",
                            paymentOrderId, paymentOrder.getPaymentOrderStatus()),
                    HttpStatus.BAD_REQUEST);
        }

        // Validar si han pasado más de 48 horas desde la finalización de la orden
        LocalDateTime limiteReversion = paymentOrder.getDateCompleted().plusHours(48);
        if (limiteReversion.isBefore(LocalDateTime.now())) {
            throw new PasarelaPagosException(
                    String.format(
                            "La orden de pago con ID '%s' no puede ser reversada porque han pasado más de 48 horas desde su finalización.",
                            paymentOrderId),
                    HttpStatus.BAD_REQUEST);
        }

        // Intentar reversar los pagos asociados a la orden
        for (PaymentEntity payment : paymentOrder.getPayments()) {
            try {
                paymentService.reversePaymentByID(payment.getPublicCode());
            } catch (Exception e) {
                log.error("Error al reversar el pago con ID '{}', asociado a la orden de pago '{}'",
                        payment.getPublicCode(), paymentOrderId, e);
                throw new PasarelaPagosException(
                        String.format(
                                "No se pudo reversar la orden de pago con ID '%s' porque ocurrió un error al reversar el pago con ID '%s'.",
                                paymentOrderId, payment.getPublicCode()),
                        HttpStatus.INTERNAL_SERVER_ERROR);
            }
        }
        NaturalPersonDetailDTO personDetailDTO = personCom
                .searchNaturalPersonDetailByIdentification(paymentOrder.getPayments().get(0).getIdentification(),
                        token);
        sendEmailService.sendEmailReversed(
                personDetailDTO.getNames(),
                List.of(personDetailDTO.getEmail()),
                PaymentStatus.REVERSED,
                paymentOrder.getTotalAmount(),
                "Banco del Pacífico",
                paymentOrder.getPayments().get(0).getProductName(),
                paymentOrder.getPayments().get(0).getIdPayment(),
                paymentOrder.getIdentification(),
                paymentOrder.getFechaCreacion().toInstant().atZone(ZoneId.systemDefault()).toLocalDate(),
                paymentOrder.getPayments().get(0).getProductId(),
                observation);

        // Cambiar el estado de la orden de pago a REVERSED y registrar la fecha de
        // cancelación
        paymentOrder.setPaymentOrderStatus(PaymentOrderStatus.REVERSED);
        paymentOrder.setFechaActualizacion(new Date());
        paymentOrder.setUsuarioCreacion("BANCO PACÍFICO");
        paymentOrderRepository.save(paymentOrder);

        log.info("La orden de pago con ID '{}' ha sido reversada exitosamente.", paymentOrderId);

        return new PaymentOrderStatusDTO(paymentOrder.getPublicCode(), paymentOrder.getPaymentOrderStatus());
    }

    private void createBillData(NaturalPersonDetailDTO personDetailDTO, PaymentOrderEntity paymentOrderEntity) {
        // Crear los datos de la factura
        BillDataCreateDto billDataCreateDto = new BillDataCreateDto();
        billDataCreateDto.setIdentificationTypeId(Long.valueOf(personDetailDTO.getIdentificationTypeId()));
        billDataCreateDto.setIdentifierDocument(personDetailDTO.getIdentification());
        billDataCreateDto.setFirstName(personDetailDTO.getFirstName());
        billDataCreateDto.setLastName(personDetailDTO.getFirstLastName());
        billDataCreateDto.setAddress(personDetailDTO.getMainAddressLine());
        billDataCreateDto.setPhoneNumber(personDetailDTO.getPhoneNumber());
        billDataCreateDto.setEmail(personDetailDTO.getEmail());
        billDataCreateDto.setPaymentOrderId(paymentOrderEntity.getIdPaymentOrder());

        billDataService.createBillData(billDataCreateDto);
    }

    private void validatePaymentIds(ClientSessionEntity clientSessionEntity, List<String> paymentIds) {
        if (!new HashSet<>(clientSessionEntity.getPendingIdPayments()).containsAll(paymentIds)) {
            throw new IllegalArgumentException("The selected pending payments do not belong to the session ID");
        }
    }

    private PaymentOrderEntity createOrderFromPayments(List<PaymentEntity> payments, String id, String identification,
            String emailNotification) {
        // Guardar y retornar la orden de pago
        return paymentOrderService.createPaymentOrderPacificoBank(payments, id, identification, emailNotification);
    }

    /**
     * Obtiene los pagos pendientes según el tipo de identificación.
     */
    private List<PaymentDataInformationDTO> getPendingPaymentsByType(String identification,
            IdentificationTypeDTO type) {
        return switch (type) {
            case IDENTIFICACION -> {
                UsersDataDTO usersData = usersCom.getUserByPersonalIdentification(identification,
                        tokenUsersMicroservice);
                paymentService.createPaymentsPendingByIdentificationByNova(usersData.getBannerId(), identification);
                yield paymentService.listAllPaymentsPendingByIdentification(identification);
            }
            case BANNER_ID -> {
                try {
                    BannerDataInformationDTO bannerData = personCom.searchNaturalPersonByBannerId(identification,
                            token);
                    if (bannerData == null) {
                        throw new PersonNotFoundException(
                                "Person not found for the given banner ID: " + identification);
                    }
                    String personIdentification = bannerData.getIdentification();
                    if (personIdentification == null || personIdentification.isEmpty()) {
                        throw new PersonNotFoundException(
                                "Person found, but identification is missing for banner ID: " + identification);
                    }
                    paymentService.createPaymentsPendingByIdentificationByNova(identification, personIdentification);
                    yield paymentService.listAllPaymentsPendingByIdentification(personIdentification);
                } catch (feign.FeignException.BadRequest e) {
                    throw new PersonNotFoundException(
                            "No identification information available for the person associated with banner ID: '"
                                    + identification + "'.");
                }
            }
        };
    }
}
