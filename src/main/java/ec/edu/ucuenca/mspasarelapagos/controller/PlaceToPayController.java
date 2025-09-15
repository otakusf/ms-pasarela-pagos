package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.SessionMapper;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.*;
import ec.edu.ucuenca.mspasarelapagos.service.PlaceToPayService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentOrderService; // 👈 importar
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderCompleteDto; // 👈 importar
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/placeToPay")
public class PlaceToPayController {

    private final PlaceToPayService placeToPayService;
    private final PaymentOrderService paymentOrderService; // 👈 inyectamos

    @PostMapping("/create-session")
    public ResponseEntity<CreateSessionControllerResponse> createSession(
            @Valid @RequestBody CreateSessionRequest requestDto,
            HttpServletRequest request) {

        String ipAddress = getClientIp(request);
        String userAgent = request.getHeader("User-Agent");

        CreateSessionResponse resp = placeToPayService.createSession(
                requestDto.getPayment(),
                requestDto.getReturnUrl(),
                ipAddress,
                userAgent,
                requestDto.getIdPaymentOrder()
        );

        return ResponseEntity.ok(new CreateSessionControllerResponse(
                resp.getRequestId(),
                resp.getProcessUrl()
        ));
    }

    @PostMapping("/status-session/{requestId}/{idPaymentOrder}/{publicCode}")
    public ResponseEntity<QuerySessionResponse> getSessionStatus(
            @PathVariable Long requestId,
            @PathVariable Long idPaymentOrder,
            @PathVariable String publicCode
    ) {
        QuerySessionResponse resp = placeToPayService.querySession(requestId);
        handleSideEffects(idPaymentOrder, publicCode, resp);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/session-summary/{requestId}/{idPaymentOrder}/{publicCode}")
    public ResponseEntity<SessionSummaryDTO> getSessionSummary(
            @PathVariable Long requestId,
            @PathVariable Long idPaymentOrder,
            @PathVariable String publicCode
    ) {
        QuerySessionResponse resp = placeToPayService.querySession(requestId);
        handleSideEffects(idPaymentOrder, publicCode, resp); // 👈 idem
        return ResponseEntity.ok(SessionMapper.toSummary(resp));
    }

    private void handleSideEffects(Long idPaymentOrder, String publicCode, QuerySessionResponse resp) {
        if (resp == null || resp.getStatus() == null || resp.getStatus().getStatus() == null) return;

        String status = resp.getStatus().getStatus();
        switch (status) {
            case "APPROVED":
            case "APPROVED_PARTIAL":
                paymentOrderService.completePaymentOrder(
                        PaymentOrderCompleteDto.builder()
                                .idPaymentOrder(idPaymentOrder)
                                .publicCode(publicCode)
                                .build()
                );
                break;

            case "PENDING":
            case "WAITING_CONFIRMATION":
            case "PENDING_VALIDATION":
                paymentOrderService.waitingConfirmationPaymentOrder(idPaymentOrder);
                break;

            case "REJECTED":
            case "FAILED":
            case "CANCELLED":
            default:
                break;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            int comma = xff.indexOf(',');
            return (comma > 0) ? xff.substring(0, comma).trim() : xff.trim();
        }
        String xri = request.getHeader("X-Real-IP");
        if (xri != null && !xri.isBlank()) return xri.trim();
        return request.getRemoteAddr();
    }
}
