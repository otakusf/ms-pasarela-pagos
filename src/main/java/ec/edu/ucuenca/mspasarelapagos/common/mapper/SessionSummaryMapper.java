package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.QuerySessionResponse;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.SessionSummaryDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class SessionSummaryMapper {

    @SuppressWarnings("unchecked")
    public static SessionSummaryDto toSummary(QuerySessionResponse resp) {
        if (resp == null) return null;

        // -------- status --------
        String status = resp.getStatus() != null ? resp.getStatus().getStatus() : null;
        String statusReason = resp.getStatus() != null ? resp.getStatus().getReason() : null;
        String statusMsg = resp.getStatus() != null ? resp.getStatus().getMessage() : null;
        String statusDate = resp.getStatus() != null ? resp.getStatus().getDate() : null;

        // -------- request fields & payer --------
        Map<String, Object> request = resp.getRequest();
        String processUrl = getRequestField(request, "_processUrl_");
        Map<String, Object> payer = request != null ? (Map<String, Object>) request.get("payer") : null;

        String payerDocument = str(payer, "document");
        String payerDocumentType = str(payer, "documentType");
        String payerName = str(payer, "name");
        String payerSurname = str(payer, "surname");
        String payerEmail = str(payer, "email");
        String payerMobile = str(payer, "mobile");

        // "fields" dentro de request (para Subtotal/fee/iva etiquetados)
        Map<String, String> requestFieldsByKey = fieldsToMapByKeyword(request);

        // -------- payment[0] --------
        Map<String, Object> p0 = firstPayment(resp.getPayment());

        // estado por pago (suele duplicar el de sesión, pero tomamos por si difiere)
        Map<String, Object> pStatus = p0 != null ? (Map<String, Object>) p0.get("status") : null;

        // referencias y medio de pago
        String reference = str(p0, "reference");
        String receipt = str(p0, "receipt");
        String authorization = str(p0, "authorization");
        Long internalReference = longVal(p0, "internalReference");
        String paymentMethod = str(p0, "paymentMethod");
        String paymentMethodName = str(p0, "paymentMethodName");
        String franchise = str(p0, "franchise");

        // amounts
        Map<String, Object> amount = p0 != null ? (Map<String, Object>) p0.get("amount") : null;
        Map<String, Object> to = amount != null ? (Map<String, Object>) amount.get("to") : null;
        BigDecimal total = big(to, "total");
        String currency = str(to, "currency");

        // processorFields (cardType, lastDigits, onTest, Subtotal/fee con etiquetas si vinieran aquí)
        Map<String, String> processorFieldsByKey = processorFieldsToMapByKeyword(p0);

        String cardType = processorFieldsByKey.get("cardType");
        String lastDigits = processorFieldsByKey.get("lastDigits");
        Boolean onTest = bool(processorFieldsByKey.get("onTest"));

        // Preferimos labels del request.fields si existen; si no, intentamos de processorFields
        String subtotalLabel = coalesce(
                requestFieldsByKey.get("Subtotal"),
                processorFieldsByKey.get("Subtotal")
        );
        String feeLabel = coalesce(
                requestFieldsByKey.get("Costo de la Transaccion"),
                requestFieldsByKey.get("Costo de la Transacción"), // por si acentos
                processorFieldsByKey.get("Costo de la Transaccion"),
                processorFieldsByKey.get("Costo de la Transacción")
        );
        String feeVatLabel = coalesce(
                requestFieldsByKey.get("IVA del costo de la transaccion"),
                requestFieldsByKey.get("IVA del costo de la transacción"),
                processorFieldsByKey.get("IVA del costo de la transaccion"),
                processorFieldsByKey.get("IVA del costo de la transacción")
        );

        return SessionSummaryDto.builder()
                .requestId(resp.getRequestId())

                .status(firstNonNull(status, str(pStatus, "status")))
                .statusReason(firstNonNull(statusReason, str(pStatus, "reason")))
                .statusMsg(firstNonNull(statusMsg, str(pStatus, "message")))
                .statusDate(firstNonNull(statusDate, str(pStatus, "date")))

                .reference(reference)
                .receipt(receipt)
                .authorization(authorization)
                .internalReference(internalReference)

                .paymentMethod(paymentMethod)
                .paymentMethodName(paymentMethodName)
                .franchise(franchise)
                .cardType(cardType)
                .lastDigits(lastDigits)
                .onTest(onTest)

                .total(total)
                .currency(currency)
                .subtotalLabel(subtotalLabel)
                .feeLabel(feeLabel)
                .feeVatLabel(feeVatLabel)

                .payerDocument(payerDocument)
                .payerDocumentType(payerDocumentType)
                .payerName(payerName)
                .payerSurname(payerSurname)
                .payerEmail(payerEmail)
                .payerMobile(payerMobile)

                .processUrl(processUrl)
                .build();
    }

    // ---------------- helpers ----------------

    @SuppressWarnings("unchecked")
    private static Map<String, Object> firstPayment(List<Map<String, Object>> payments) {
        if (payments == null || payments.isEmpty()) return null;
        return payments.get(0);
    }

    private static String str(Map<String, Object> map, String key) {
        if (map == null) return null;
        Object v = map.get(key);
        return v != null ? String.valueOf(v) : null;
    }

    private static Long longVal(Map<String, Object> map, String key) {
        if (map == null) return null;
        Object v = map.get(key);
        if (v instanceof Number) return ((Number) v).longValue();
        try { return v != null ? Long.parseLong(String.valueOf(v)) : null; } catch (Exception e) { return null; }
    }

    private static BigDecimal big(Map<String, Object> map, String key) {
        if (map == null) return null;
        Object v = map.get(key);
        if (v == null) return null;
        if (v instanceof BigDecimal) return (BigDecimal) v;
        if (v instanceof Number) return BigDecimal.valueOf(((Number) v).doubleValue());
        try { return new BigDecimal(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> processorFieldsToMapByKeyword(Map<String, Object> payment) {
        // processorFields: [{keyword:"cardType", value:"C"}, ...]
        if (payment == null) return Map.of();
        Object pf = payment.get("processorFields");
        if (!(pf instanceof List<?> list)) return Map.of();

        java.util.HashMap<String, String> out = new java.util.HashMap<>();
        for (Object o : list) {
            if (o instanceof Map<?, ?> m) {
                Object k = m.get("keyword");
                Object v = m.get("value");
                if (k != null && v != null) {
                    out.put(String.valueOf(k), String.valueOf(v));
                }
            }
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> fieldsToMapByKeyword(Map<String, Object> request) {
        // request.fields: [{keyword:"Subtotal", value:"$45,00", displayOn:"both"}, ...]
        if (request == null) return Map.of();
        Object fields = request.get("fields");
        if (!(fields instanceof List<?> list)) return Map.of();

        java.util.HashMap<String, String> out = new java.util.HashMap<>();
        for (Object o : list) {
            if (o instanceof Map<?, ?> m) {
                Object k = m.get("keyword");
                Object v = m.get("value");
                if (k != null && v != null) {
                    out.put(String.valueOf(k), String.valueOf(v));
                }
            }
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    private static String getRequestField(Map<String, Object> request, String keyword) {
        if (request == null) return null;
        Object fields = request.get("fields");
        if (!(fields instanceof List<?> list)) return null;
        for (Object o : list) {
            if (o instanceof Map<?, ?> m) {
                if (Objects.equals(m.get("keyword"), keyword)) {
                    Object v = m.get("value");
                    return v != null ? String.valueOf(v) : null;
                }
            }
        }
        return null;
    }

    private static Boolean bool(String v) {
        if (v == null) return null;
        return "true".equalsIgnoreCase(v) || "1".equals(v);
        // si PlaceToPay devolviera boolean real, arriba lo convertimos a String
    }

    @SafeVarargs
    private static <T> T coalesce(T... vals) {
        for (T v : vals) if (v != null && !"".equals(v)) return v;
        return null;
    }

    private static <T> T firstNonNull(T a, T b) { return a != null ? a : b; }
}

