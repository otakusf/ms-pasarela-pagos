package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.PersonDataInformationMapper;
import ec.edu.ucuenca.mspasarelapagos.comunication.PersonCom;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.NoPendingPaymentsException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PersonNotFoundException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreatePaymentOrderDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDataInformationDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PendingPaymentsDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PersonDataInformationDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ClientSessionEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.IdentificationTypeDTO;
import ec.edu.ucuenca.mspasarelapagos.service.ClientSessionService;
import ec.edu.ucuenca.mspasarelapagos.service.PacificoBankService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PacificoBankServiceImpl implements PacificoBankService {
    private final PersonCom personCom;
    private final PaymentService paymentService;
    private final PersonDataInformationMapper personDataInformationMapper;
    private final ClientSessionService clientSessionService;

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
    public PaymentOrderEntity createPaymentOrder(CreatePaymentOrderDTO paymentOrderEntity) {

        return null;
    }

    /**
     * Obtiene los pagos pendientes según el tipo de identificación.
     */
    private List<PaymentDataInformationDTO> getPendingPaymentsByType(String identification, IdentificationTypeDTO type) {
        return switch (type) {
            case IDENTIFICACION -> paymentService.listAllPaymentsPendingByIdentification(identification);
            case BANNER_ID -> paymentService.listAllPaymentsPendingByIdentification(identification);
            default -> throw new IllegalArgumentException("Invalid IdentificationType: " + type);
        };
    }

    /**
     * Obtiene la información de la persona según el tipo de identificación.
     */
    private PersonDataInformationDTO getPersonDataInformation(String identification, IdentificationTypeDTO type) {
        return Optional.ofNullable(personCom.searchNaturalPersonByIdentification(identification, "noToken"))
                .map(personDataInformationMapper::getPersonDataInformation)
                .orElseThrow(() -> new PersonNotFoundException("Person not found for the given identification"));
    }
}