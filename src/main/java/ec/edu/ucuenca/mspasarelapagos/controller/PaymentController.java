package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.domain.Payment;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;
/*
    @PostMapping("/createPendingPayment/")
    public ResponseEntity<Payment> createPendingPayment(@RequestBody String payment) {
        Payment newPayment = paymentService.createPendingPayment(payment);
        return ResponseEntity.ok().body(newPayment);
    }*/

   @PostMapping("/createPendingPayment/")
    public ResponseEntity<Payment> createPendingPayment(@RequestBody Payment payment) {
        Payment newPayment = paymentService.createPendingPayment(payment);
        return ResponseEntity.ok().body(newPayment);
    }

    @PostMapping("/completePayment/{idPayment}")
    public ResponseEntity<Payment> completePayment(@PathVariable Long idPayment) {
        Payment newPayment = paymentService.completePayment(idPayment);
        return ResponseEntity.ok().body(newPayment);
    }

    @PostMapping("/allPaymentLastDay/{idPerson}/{nameStatusPayment}")
    public ResponseEntity<List<Payment>> allPaymentLastDay(@PathVariable String idPerson, @PathVariable String nameStatusPayment) {
        List<Payment> listPayment= paymentService.ListAllPaymentsLastOneDay(idPerson, nameStatusPayment);
        return ResponseEntity.ok().body(listPayment);
    }

    @PostMapping("/deletePayment/{idPayment}")
    public ResponseEntity<Payment> deletePayment(@PathVariable Long idPayment) {
        Payment newPayment = paymentService.deletePayment(idPayment);
        return ResponseEntity.ok().body(newPayment);
    }


}
