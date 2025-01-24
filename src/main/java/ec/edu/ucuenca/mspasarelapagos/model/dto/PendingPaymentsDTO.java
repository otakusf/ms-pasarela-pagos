package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
public class PendingPaymentsDTO {
    private String sessionId;
    private PersonDataInformationDTO personDataInformation;
    private List<PaymentDataInformationDTO> pendingPayments;
}
