package ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay;

import java.math.BigDecimal;

public record SessionSummaryDTO(
        String reference,
        BigDecimal total,
        String status
) {}