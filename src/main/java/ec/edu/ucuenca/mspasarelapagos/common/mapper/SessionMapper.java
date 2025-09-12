package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.QuerySessionResponse;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.SessionSummaryDTO;

import java.math.BigDecimal;
import java.util.Map;

public class SessionMapper {

    public static SessionSummaryDTO toSummary(QuerySessionResponse q) {
        String reference = null;
        BigDecimal total = null;

        if (q.getPayment() != null) {
            Object refObj = ((Map<?, ?>) q.getPayment()).get("reference");
            reference = refObj != null ? refObj.toString() : null;

            Object amountObj = ((Map<?, ?>) q.getPayment()).get("amount");
            if (amountObj instanceof Map<?, ?> amount) {
                Object totalObj = amount.get("total");
                if (totalObj != null) {
                    total = new BigDecimal(totalObj.toString());
                }
            }
        } else if (q.getRequest() != null) {
            Object reqPaymentObj = ((Map<?, ?>) q.getRequest()).get("payment");
            if (reqPaymentObj instanceof Map<?, ?> reqPay) {
                Object refObj = reqPay.get("reference");
                reference = refObj != null ? refObj.toString() : reference;

                Object amountObj = reqPay.get("amount");
                if (amountObj instanceof Map<?, ?> amount) {
                    Object totalObj = amount.get("total");
                    if (totalObj != null) {
                        total = new BigDecimal(totalObj.toString());
                    }
                }
            }
        }

        String status = q.getStatus() != null ? q.getStatus().getStatus() : "UNKNOWN";
        return new SessionSummaryDTO(reference, total, status);
    }
}

