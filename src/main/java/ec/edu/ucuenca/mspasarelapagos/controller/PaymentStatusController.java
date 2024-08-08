package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.domain.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentStatusEntity;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentStatusService;
import ec.edu.ucuenca.mspasarelapagos.service.impl.PaymentStatusServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/paymentStatus")
public class PaymentStatusController {

    private final PaymentStatusService paymentStatusService;

    @PostMapping("/createPaymentStatus/")
    public ResponseEntity<PaymentStatus> createPaymentStatus(PaymentStatus paymentStatus) {
        PaymentStatus newPaymentStatus = paymentStatusService.createPaymentStatus(paymentStatus);
        return ResponseEntity.ok().body(newPaymentStatus);
    }
}
