package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreatePayentOrderDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/paymentOrder")
@Validated
public class PaymentOrderController {
    private final PaymentOrderService paymentOrderService;

    @GetMapping("/findContinuingEducationPaymentOrder/{identification}")
    public ResponseEntity<List<PaymentOrderEntity>> findContinuingEducationPaymentOrder(@PathVariable String identification) {
        List<PaymentOrderEntity> paymentOrder = paymentOrderService.getPaymentOrderByContinuingEducation(identification);
        return ResponseEntity.ok(paymentOrder);
    }

    @PostMapping("/createPaymentOrder")
    public ResponseEntity<PaymentOrderEntity> createPaymentOrder(
            @Valid @RequestBody CreatePayentOrderDTO paymentOrder
    ) {
        PaymentOrderEntity newPaymentOrder = paymentOrderService.createPaymentOrder(paymentOrder);
        return ResponseEntity.ok().body(newPaymentOrder);
    }
}
