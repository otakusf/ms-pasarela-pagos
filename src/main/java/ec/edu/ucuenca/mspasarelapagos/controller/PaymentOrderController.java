package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreatePayentOrderDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderTransferPendingDto;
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
    public ResponseEntity<List<PaymentOrderDto>> findContinuingEducationPaymentOrder(@PathVariable String identification) {
        List<PaymentOrderDto> paymentOrder = paymentOrderService.findPaymentOrderByContinuingEducation(identification);
        return ResponseEntity.ok(paymentOrder);
    }

    @PostMapping("/createPaymentOrder")
    public ResponseEntity<PaymentOrderDto> createPaymentOrder(
            @Valid @RequestBody CreatePayentOrderDTO paymentOrder
    ) {
        PaymentOrderDto newPaymentOrder = paymentOrderService.createPaymentOrder(paymentOrder);
        return ResponseEntity.ok().body(newPaymentOrder);
    }

    /**
     * Method that updates the type of payment plataform by id payment order and id type
     * plataform
     *
     * @param idPaymentOrder,          id payment to update
     * @param idTypePlataformPay, id type plataform for update
     * @return payment
     */
    @PutMapping("/changeTypePlataformPay/{idPaymentOrder}/{idTypePlataformPay}")
    public ResponseEntity<PaymentOrderDto> changeTypePlataformPay(@PathVariable Long idPaymentOrder,
                                                                  @PathVariable Long idTypePlataformPay) {
        PaymentOrderDto newPayment = paymentOrderService.changeTypePlataformPay(idPaymentOrder, idTypePlataformPay);
        return ResponseEntity.ok().body(newPayment);
    }

    /**
     * Method that upload to alfresco the image of type payment transfer and update
     * the id imagen in payment
     *
     * @param paymentTransferPendingDto
     * @return
     */
    @PutMapping("/transferPaymentPending")
    public ResponseEntity<PaymentOrderDto> TransferPaymentPending(
            PaymentOrderTransferPendingDto paymentTransferPendingDto
    ) {
        PaymentOrderDto newPayment = paymentOrderService.paymentOrderTransferPending(paymentTransferPendingDto);
        return ResponseEntity.ok().body(newPayment);
    }
}
