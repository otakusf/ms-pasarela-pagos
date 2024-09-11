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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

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

    @PostMapping("/completePayment")
    public ResponseEntity<PaymentDto> completePayment(@RequestBody PaymentCompleteDto paymentCompleteDto) {
        PaymentDto newPayment = paymentService.completePayment(paymentCompleteDto);
        return ResponseEntity.ok().body(newPayment);
    }

    @PostMapping("/allPaymentLastDay/{identification}")
    public ResponseEntity<List<PaymentDto>> allPaymentLastDay(@PathVariable String identification) {
        List<PaymentDto> listPayment= paymentService.ListAllPaymentsLastOneDay(identification);
        return ResponseEntity.ok().body(listPayment);
    }

    @PostMapping("/allPaymentLastDayByStatus/{identification}/{nameStatusPayment}")
    public ResponseEntity<List<PaymentDto>> allPaymentLastDayByStatus(@PathVariable String identification, @PathVariable String nameStatusPayment) {
        List<PaymentDto> listPayment= paymentService.ListAllPaymentsLastOneDayByStatus( identification, nameStatusPayment);
        return ResponseEntity.ok().body(listPayment);
    }

    @PostMapping("/deletePayment/{idPayment}")
    public ResponseEntity<PaymentDto> deletePayment(@PathVariable Long idPayment) {
        PaymentDto newPayment = paymentService.deletePayment(idPayment);
        return ResponseEntity.ok().body(newPayment);
    }

    @PostMapping("/transferPaymentPending")
    public ResponseEntity<PaymentDto> TransferPaymentPending(@RequestParam("idImage") MultipartFile imageFile, @RequestParam("idPayment") Long idPayment, @RequestParam("identification") String identification) {
        PaymentTransferPendingDto paymentTransferPendingDto=new PaymentTransferPendingDto();
        paymentTransferPendingDto.setFileImage(imageFile);
        paymentTransferPendingDto.setIdPayment(idPayment);
        paymentTransferPendingDto.setIdentification(identification);
        PaymentDto newPayment = paymentService.TransferPaymentPending(paymentTransferPendingDto);
        return ResponseEntity.ok().body(newPayment);
    }
}
