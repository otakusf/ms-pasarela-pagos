package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransferDto;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentTransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class payment coupon controller by different process crud by payment coupon
 * 
 * @author mayra.llanos
 * @version 1.0.0
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/paymentTransfer")
public class PaymentTransferController {

    private final PaymentTransferService paymentTransferService;

    /**
     * @return payment coupon
     */
    @PostMapping("/createPaymentTransfer")
    public ResponseEntity<PaymentTransferDto> createPaymentTrasnfer(
            @Valid @RequestBody PaymentTransferDto paymentTransferDto) {
        PaymentTransferDto newPaymentTransfer = paymentTransferService.createPaymentTransfer(paymentTransferDto);
        return ResponseEntity.ok().body(newPaymentTransfer);
    }

    /**
     * @return coupon found
     */
    @GetMapping("/findPaymentTransferByIdPayment/{paymentOrderId}")
    public ResponseEntity<PaymentTransferDto> findTransferByPaymnet(@PathVariable Long paymentOrderId) {
        PaymentTransferDto paymentTransferDto = paymentTransferService.findPaymentTransferByIdPayment(paymentOrderId);
        return ResponseEntity.ok().body(paymentTransferDto);
    }

    @GetMapping("/getImageId/{idPaymentOrder}")
    public ResponseEntity<String> getImageId(@PathVariable Long idPaymentOrder) {
        String imageId = paymentTransferService.getImageId(idPaymentOrder);
        return ResponseEntity.ok().body(imageId);
    }

}
