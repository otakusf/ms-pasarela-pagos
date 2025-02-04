package ec.edu.ucuenca.mspasarelapagos.controller;


import ec.edu.ucuenca.mspasarelapagos.model.dto.CreatePaymentOrderDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderStatusDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PendingPaymentsDTO;
import ec.edu.ucuenca.mspasarelapagos.model.enums.IdentificationTypeDTO;
import ec.edu.ucuenca.mspasarelapagos.service.PacificoBankService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Class Pacifico Bank controller by different process by comunnication with pacifico bank
 *
 * @author jonnathan.valdez
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/pacificoBank")
public class PacificoBankController {
    private final PacificoBankService pacificoBankService;

    @GetMapping("/pending-payments")
    public ResponseEntity<PendingPaymentsDTO> getPendingPayments(
            @RequestParam String identification,
            @RequestParam IdentificationTypeDTO identificationType) {
        PendingPaymentsDTO response = pacificoBankService.getPendingPayments(identification, identificationType);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/create-payment-order")
    public ResponseEntity<PaymentOrderStatusDTO> createPaymentOrder(
            @RequestBody CreatePaymentOrderDTO paymentOrderEntity) {
        PaymentOrderStatusDTO response = pacificoBankService.createPaymentOrder(paymentOrderEntity);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/payment-order-status/{paymentOrderId}")
    public ResponseEntity<PaymentOrderStatusDTO> getPaymentOrderStatus(@PathVariable String paymentOrderId) {
        PaymentOrderStatusDTO response = pacificoBankService.getPaymentOrderStatus(paymentOrderId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reverse-payment-order/{paymentOrderId}")
    public ResponseEntity<PaymentOrderStatusDTO> reversePaymentOrder(
            @PathVariable String paymentOrderId,
            @RequestParam String observation) {
        PaymentOrderStatusDTO response = pacificoBankService.reversePaymentOrder(paymentOrderId, observation);
        return ResponseEntity.ok(response);
    }
}
