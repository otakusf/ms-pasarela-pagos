package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.PersonDataInformationMapper;
import ec.edu.ucuenca.mspasarelapagos.comunication.PersonCom;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.NoPendingPaymentsException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PersonNotFoundException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.*;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ClientSessionEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.IdentificationTypeDTO;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.mspasarelapagos.service.ClientSessionService;
import ec.edu.ucuenca.mspasarelapagos.service.PacificoBankService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentOrderService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PacificoBankServiceImpl implements PacificoBankService {
    private final PersonCom personCom;
    private final PaymentService paymentService;
    private final PersonDataInformationMapper personDataInformationMapper;
    private final ClientSessionService clientSessionService;
    private final PaymentOrderService paymentOrderService;

    @Override
    public PendingPaymentsDTO getPendingPayments(String identification, IdentificationTypeDTO type) {
        // Validación temprana del tipo de identificación
        if (type == null) {
            throw new IllegalArgumentException("IdentificationType cannot be null");
        }

        // Obtener pagos pendientes según el tipo de identificación
        List<PaymentDataInformationDTO> payments = getPendingPaymentsByType(identification, type);

        // Obtener información de la persona
        PersonDataInformationDTO personDataInformation = getPersonDataInformation(identification, type);

        // Si no hay pagos pendientes, lanzar una excepción
        if (payments.isEmpty()) {
            throw new NoPendingPaymentsException("No pending payments found for the given identification");
        }

        // Ordenar los pagos pendientes por fecha (más antiguos primero)
        payments.sort(Comparator.comparing(PaymentDataInformationDTO::getMaxPaymentDate));

        //ID de sesión
        UUID sessionId = UUID.randomUUID();

        // Sacar los id de los pagos pendientes de la lista
        List<String> pendingIdPayments = payments.stream()
                .map(PaymentDataInformationDTO::getPaymentId)
                .toList();

        // Crear una nueva sesión
        ClientSessionEntity session = new ClientSessionEntity();
        session.setIdClientSession(sessionId.toString());
        session.setPendingIdPayments(pendingIdPayments);

        // Guardar la sesión en la base de datos
        clientSessionService.createSession(session);

        // Retornar el DTO con la información
        return new PendingPaymentsDTO(sessionId.toString(), personDataInformation, payments);
    }

    @Override
    public PaymentOrderStatusDTO createPaymentOrder(CreatePaymentOrderDTO paymentOrderDTO) {
        // Validar la sesión del cliente
        var clientSession = clientSessionService.isSessionValid(paymentOrderDTO.getSessionId());

        // Validar los IDs de pago
        validatePaymentIds(clientSession, paymentOrderDTO.getPaymentIds());

        // Obtener los pagos correspondientes
        var payments = paymentService.findPaymentsByPublicCode(paymentOrderDTO.getPaymentIds());

        // Completar los pagos
        completePayments(payments);

        // Crear la orden de pago
        var orderEntity = createOrderFromPayments(payments, clientSession.getIdClientSession(), paymentOrderDTO.getIdentification());

        // Retornar el estado de la orden
        return new PaymentOrderStatusDTO(orderEntity.getPublicCode(), orderEntity.getPaymentOrderStatus());
    }

    @Override
    public PaymentOrderStatusDTO getPaymentOrderStatus(String paymentOrderId) {
        return paymentOrderService.getStatusPaymentOrderByPublicCode(paymentOrderId);
    }

    @Override
    public PaymentOrderStatusDTO reversePaymentOrder(String paymentOrderId) {
        PaymentOrderEntity paymentOrder = paymentOrderService.getPaymentOrderByPublicCode(paymentOrderId);
        if (paymentOrder.getPaymentOrderStatus() != PaymentOrderStatus.COMPLETED) {
            throw new PasarelaPagosException(
                    String.format("La orden de pago con ID '%s' no puede ser reversada porque su estado actual es '%s'. El estado requerido es 'COMPLETED'.",
                            paymentOrderId, paymentOrder.getPaymentOrderStatus()),
                    HttpStatus.BAD_REQUEST
            );
        }
        for(PaymentEntity payment : paymentOrder.getPayments()) {

        }
        return null;
    }

    private void completePayments(List<PaymentEntity> payments) {
        payments.forEach(payment -> {
            try {
                var paymentComplete = new PaymentCompleteDto(payment.getIdPayment(), payment.getPublicCode());
                paymentService.completePayment(paymentComplete);
            } catch (Exception e) {
                log.error("Error completing payment with ID: {}", payment.getIdPayment(), e);
                throw new PasarelaPagosException(
                        "Error completing payment with ID: " + payment.getPublicCode(),
                        HttpStatus.INTERNAL_SERVER_ERROR
                );
            }
        });
    }

    private void validatePaymentIds(ClientSessionEntity clientSessionEntity, List<String> paymentIds) {
        if (!clientSessionEntity.getPendingIdPayments().containsAll(paymentIds)) {
            throw new IllegalArgumentException("The selected pending payments do not belong to the session ID");
        }
    }

    private PaymentOrderEntity createOrderFromPayments(List<PaymentEntity> payments, String id, String identification) {
        // Calcular el monto total de los pagos
        BigDecimal totalAmount = calculateTotalAmount(payments);

        // Obtener la fecha más antigua de los pagos
        LocalDateTime oldestDate = findOldestPaymentDate(payments)
                .orElseThrow(() -> new IllegalStateException("No valid payment date found in the payments list"));

        // Crear y configurar la entidad PaymentOrderEntity
        PaymentOrderEntity paymentOrder = buildPaymentOrder(id, identification, payments, totalAmount, oldestDate);

        // Guardar y retornar la orden de pago
        return paymentOrderService.createPaymentOrder(paymentOrder);
    }

    private BigDecimal calculateTotalAmount(List<PaymentEntity> payments) {
        return payments.stream()
                .map(PaymentEntity::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Optional<LocalDateTime> findOldestPaymentDate(List<PaymentEntity> payments) {
        return payments.stream()
                .map(PaymentEntity::getPaymentDate)
                .filter(Objects::nonNull) // Filtrar fechas nulas
                .min(LocalDateTime::compareTo);
    }

    private PaymentOrderEntity buildPaymentOrder(String id, String identification, List<PaymentEntity> payments,
                                                 BigDecimal totalAmount, LocalDateTime oldestDate) {
        PaymentOrderEntity paymentOrder = new PaymentOrderEntity();
        paymentOrder.setPublicCode(id);
        paymentOrder.setIdentification(identification);
        paymentOrder.setPayments(payments);
        paymentOrder.setTotalAmount(totalAmount);
        paymentOrder.setValidUntil(oldestDate);
        paymentOrder.setPaymentOrderStatus(PaymentOrderStatus.PENDING);
        paymentOrder.setObservation("Orden de pago creado por el Banco del Pacífico");
        paymentOrder.setFechaCreacion(new Date());
        paymentOrder.setUsuarioCreacion("Banco del Pacífico");
        return paymentOrder;
    }

    /**
     * Obtiene los pagos pendientes según el tipo de identificación.
     */
    private List<PaymentDataInformationDTO> getPendingPaymentsByType(String identification, IdentificationTypeDTO type) {
        return switch (type) {
            case IDENTIFICACION -> paymentService.listAllPaymentsPendingByIdentification(identification);
            case BANNER_ID -> {
                BannerDataInformationDTO bannerData = personCom.searchNaturalPersonByBannerId(identification);
                if (bannerData == null) {
                    throw new PersonNotFoundException("Person not found for the given banner ID: " + identification);
                }
                String personIdentification = bannerData.getIdentification();
                if (personIdentification == null || personIdentification.isEmpty()) {
                    throw new PersonNotFoundException("Person found, but identification is missing for banner ID: " + identification);
                }
                yield paymentService.listAllPaymentsPendingByIdentification(personIdentification);
            }
        };
    }

    /**
     * Obtiene la información de la persona según el tipo de identificación.
     */
    private PersonDataInformationDTO getPersonDataInformation(String identification, IdentificationTypeDTO type) {
        return switch (type) {
            case IDENTIFICACION -> Optional.ofNullable(personCom.searchNaturalPersonByIdentification(identification, "noToken"))
                    .map(personDataInformationMapper::getPersonDataInformation)
                    .orElseThrow(() -> new PersonNotFoundException("Person not found for the given identification: " + identification));
            case BANNER_ID -> {
                BannerDataInformationDTO bannerData = personCom.searchNaturalPersonByBannerId(identification);
                if (bannerData == null) {
                    throw new PersonNotFoundException("Person not found for the given banner ID: " + identification);
                }
                String personIdentification = bannerData.getIdentification();
                if (personIdentification == null || personIdentification.isEmpty()) {
                    throw new PersonNotFoundException("Person found, but identification is missing for banner ID: " + identification);
                }
                yield Optional.ofNullable(personCom.searchNaturalPersonByIdentification(personIdentification, "noToken"))
                        .map(personDataInformationMapper::getPersonDataInformation)
                        .orElseThrow(() -> new PersonNotFoundException("Person not found for the given identification derived from banner ID: " + identification));
            }
        };
    }
}