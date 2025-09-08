package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.CreateSessionControllerResponse;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.CreateSessionRequest;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.CreateSessionResponse;
import ec.edu.ucuenca.mspasarelapagos.service.PlaceToPayService;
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

    @PostMapping("/create-session")
    public ResponseEntity<CreateSessionControllerResponse> createSession(
            @Valid @RequestBody CreateSessionRequest requestDto,
            HttpServletRequest request) {

        String ipAddress = getClientIp(request);
        String userAgent = request.getHeader("User-Agent");

        // Llama al service y obtiene la respuesta de PlaceToPay (requestId, processUrl)
        CreateSessionResponse resp = placeToPayService.createSession(
                requestDto.getPayment(),
                requestDto.getReturnUrl(),
                ipAddress,
                userAgent
        );

        // Devuelve al front solo lo que necesita para abrir el checkout
        return ResponseEntity.ok(new CreateSessionControllerResponse(
                resp.getRequestId(),
                resp.getProcessUrl()
        ));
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

