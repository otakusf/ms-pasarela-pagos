package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCompleteDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransferPendingDto;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/createPendingPayment/")
    public ResponseEntity<PaymentDto> createPendingPayment(@Valid @RequestBody PaymentCreateDto payment) {
        PaymentDto newPayment = paymentService.createPendingPayment(payment);
        return ResponseEntity.ok().body(newPayment);
    }

    @PutMapping("/completePayment")
    public ResponseEntity<PaymentDto> completePayment(@RequestBody PaymentCompleteDto paymentCompleteDto) {
        PaymentDto newPayment = paymentService.completePayment(paymentCompleteDto);
        return ResponseEntity.ok().body(newPayment);
    }

    @PutMapping("/changeTypePlataformPay/{idPayment}/{idTypePlataformPay}")
    public ResponseEntity<PaymentDto> changeTypePlataformPay(@PathVariable Long idPayment,
            @PathVariable Long idTypePlataformPay) {
        PaymentDto newPayment = paymentService.changeTypePlataformPay(idPayment, idTypePlataformPay);
        return ResponseEntity.ok().body(newPayment);
    }

    @PutMapping("/transferPaymentPending")
    public ResponseEntity<PaymentDto> TransferPaymentPending(PaymentTransferPendingDto paymentTransferPendingDto) {
        PaymentDto newPayment = paymentService.TransferPaymentPending(paymentTransferPendingDto);
        return ResponseEntity.ok().body(newPayment);
    }

    @GetMapping("/allPendingPaymentsByIdentification/{identification}")
    public ResponseEntity<List<PaymentDto>> allPendingPaymentByIdentification(@PathVariable String identification) {
        List<PaymentDto> listPayment = paymentService.ListAllPaymentPendingByIdentification(identification);
        return ResponseEntity.ok().body(listPayment);
    }

    @GetMapping("/allPaymentLastDay/{identification}")
    public ResponseEntity<List<PaymentDto>> allPaymentLastDay(@PathVariable String identification) {
        List<PaymentDto> listPayment = paymentService.ListAllPaymentsLastOneDay(identification);
        return ResponseEntity.ok().body(listPayment);
    }

    @GetMapping("/allPaymentLastDayByStatus/{identification}/{nameStatusPayment}")
    public ResponseEntity<List<PaymentDto>> allPaymentLastDayByStatus(@PathVariable String identification,
            @PathVariable String nameStatusPayment) {
        List<PaymentDto> listPayment = paymentService.ListAllPaymentsLastOneDayByStatus(identification,
                nameStatusPayment);
        return ResponseEntity.ok().body(listPayment);
    }

    @GetMapping("/listAllPaymentsByDayRange/{firstDate}/{secondDate}")
    public ResponseEntity<List<PaymentDto>> allPaymentsByDayRange(@PathVariable LocalDateTime firstDate,
            @PathVariable LocalDateTime secondDate) {
        List<PaymentDto> listPayment = paymentService.ListAllPaymentsByDayRange(firstDate, secondDate);
        return ResponseEntity.ok().body(listPayment);
    }

    @GetMapping("/listAllPaymentsByCurrentDay")
    public ResponseEntity<List<PaymentDto>> allPaymentsByCurrentDay() {
        List<PaymentDto> listPayment = paymentService.ListAllPaymentsByCurrentDay();
        return ResponseEntity.ok().body(listPayment);
    }

    @DeleteMapping("/deletePayment/{idPayment}")
    public ResponseEntity<PaymentDto> deletePayment(@PathVariable Long idPayment) {
        PaymentDto newPayment = paymentService.deletePayment(idPayment);
        return ResponseEntity.ok().body(newPayment);
    }

}
