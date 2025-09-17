package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.SessionSummaryMapper;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.*;
import ec.edu.ucuenca.mspasarelapagos.service.PlaceToPayService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/placeToPay")
@Slf4j
public class PlaceToPayController {

    private final PlaceToPayService placeToPayService;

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
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/session-summary/{requestId}/{idPaymentOrder}/{publicCode}")
    public ResponseEntity<SessionSummaryDto> getSessionSummary(
            @PathVariable Long requestId,
            @PathVariable Long idPaymentOrder,
            @PathVariable String publicCode
    ) {
        QuerySessionResponse resp = placeToPayService.querySession(requestId);

        SessionSummaryDto summary = SessionSummaryMapper.toSummary(resp);
        if (summary == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/review-waiting-confirmation")
    public ResponseEntity<WaitingConfirmationReviewResponse> reviewWaitingConfirmation(
            @RequestParam(name = "dryRun", defaultValue = "true") boolean dryRun
    ) {
        log.info("Invocando revisión de WAITING_CONFIRMATION dryRun={}", dryRun);
        WaitingConfirmationReviewResponse summary = placeToPayService.reviewWaitingConfirmation(dryRun);
        log.info("Revisión completada: totalReviewed={} approved={} rejected={} noAction={} errors={}",
                summary.getTotalReviewed(),
                summary.getTotalApproved(),
                summary.getTotalRejected(),
                summary.getTotalNoAction(),
                summary.getTotalErrors());
        return ResponseEntity.ok(summary);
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
