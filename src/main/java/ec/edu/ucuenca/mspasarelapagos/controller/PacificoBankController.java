package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreatePaymentOrderPacificoBankDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderStatusDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PendingPaymentsDTO;
import ec.edu.ucuenca.mspasarelapagos.model.enums.IdentificationTypeDTO;
import ec.edu.ucuenca.mspasarelapagos.service.PacificoBankService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class Pacifico Bank controller by different process by comunnication with
 * pacifico bank
 *
 * @author jonnathan.valdez
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/pacificoBank")
@Validated
public class PacificoBankController {
    private final PacificoBankService pacificoBankService;

    @GetMapping("/pending-payments")
    public ResponseEntity<PendingPaymentsDTO> getPendingPayments(
            @RequestParam @NotBlank String identification,
            @RequestParam @NotNull IdentificationTypeDTO identificationType) {
        PendingPaymentsDTO response = pacificoBankService.getPendingPayments(identification, identificationType);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/pay-pending-payments")
    public ResponseEntity<PaymentOrderStatusDTO> payPendingPayments(
            @RequestBody @Valid CreatePaymentOrderPacificoBankDTO paymentOrderEntity) throws UCuencaException {
        PaymentOrderStatusDTO response = pacificoBankService.payPendingPayments(paymentOrderEntity);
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
