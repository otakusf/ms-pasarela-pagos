package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentStatusDto;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/paymentStatus")
public class PaymentStatusController {

    private final PaymentStatusService paymentStatusService;

    @PostMapping("/createPaymentStatus/")
    public ResponseEntity<PaymentStatusDto> createPaymentStatus(@Valid @RequestBody PaymentStatusDto paymentStatus) {
        PaymentStatusDto newPaymentStatus = paymentStatusService.createPaymentStatus(paymentStatus);
        return ResponseEntity.ok().body(newPaymentStatus);
    }
}
