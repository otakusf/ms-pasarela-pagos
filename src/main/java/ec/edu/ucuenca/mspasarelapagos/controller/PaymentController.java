package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCompleteDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransferPendingDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PayphoneConfirmationResDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PayphoneTransactionDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.RejectPaymentDto;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import ec.edu.ucuenca.mspasarelapagos.service.PayphoneService;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Class payment controller by different process crud by payment
 * 
 * @author mayra.llanos
 * @version 1.0.0
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;
    private final PayphoneService payphoneService;

    /**
     * Method that creates payment pending by object payment create
     * 
     * @param payment
     * @return payment
     */
    @PostMapping("/createPendingPayment/")
    public ResponseEntity<PaymentDto> createPendingPayment(@Valid @RequestBody PaymentCreateDto payment) {
        PaymentDto newPayment = paymentService.createPendingPayment(payment);
        return ResponseEntity.ok().body(newPayment);
    }

    /**
     * Method that updates payment pending to status complete by object payment
     * complete
     * 
     * @param paymentCompleteDto that object payment complete
     * @return payment
     */
    @PutMapping("/completePayment")
    public ResponseEntity<PaymentDto> completePayment(@RequestBody PaymentCompleteDto paymentCompleteDto) {
        PaymentDto newPayment = paymentService.completePayment(paymentCompleteDto);
        return ResponseEntity.ok().body(newPayment);
    }

//    /**
//     * Method that updates payment review to status reject by object payment
//     * complete
//     *
//     * @param rejectPayment that will be rejected
//     * @return payment
//     */
//    @PutMapping("/rejectPayment/")
//    public ResponseEntity<PaymentDto> rejectedPayment(@RequestBody RejectPaymentDto rejectPayment) {
//        PaymentDto newPayment = paymentService.rejectPayment(rejectPayment);
//        return ResponseEntity.ok().body(newPayment);
//    }

//    /**
//     * Method that updates the type of payment plataform by id payment and id type
//     * plataform
//     *
//     * @param idPayment,          id payment to update
//     * @param idTypePlataformPay, id type plataform for update
//     * @return payment
//     */
//    @PutMapping("/changeTypePlataformPay/{idPayment}/{idTypePlataformPay}")
//    public ResponseEntity<PaymentDto> changeTypePlataformPay(@PathVariable Long idPayment,
//            @PathVariable Long idTypePlataformPay) {
//        PaymentDto newPayment = paymentService.changeTypePlataformPay(idPayment, idTypePlataformPay);
//        return ResponseEntity.ok().body(newPayment);
//    }

    /**
     * Method that upload to alfresco the image of type payment transfer and update
     * the id imagen in payment
     * 
     * @param paymentTransferPendingDto
     * @return
     */
//    @PutMapping("/transferPaymentPending")
//    public ResponseEntity<PaymentDto> TransferPaymentPending(PaymentTransferPendingDto paymentTransferPendingDto) {
//        PaymentDto newPayment = paymentService.TransferPaymentPending(paymentTransferPendingDto);
//        return ResponseEntity.ok().body(newPayment);
//    }

    /**
     * Method that lists all payments pending by identification
     * 
     * @param identification, identification of person for search
     * @return list Payment , list of payments pending
     */
    @GetMapping("/allPendingPaymentsByIdentification/{identification}")
    public ResponseEntity<List<PaymentDto>> allPendingPaymentByIdentification(@PathVariable String identification) {
        List<PaymentDto> listPayment = paymentService.ListAllPaymentPendingByIdentification(identification);
        return ResponseEntity.ok().body(listPayment);
    }

    /**
     * Method to fetch payment details by paymentId
     * 
     * @param paymentId
     * @return Payment details
     */
    @GetMapping("/id/{paymentId}")
    public ResponseEntity<PaymentDto> paymentDetailsByPaymentId(@PathVariable Long paymentId) {
        PaymentDto listPayment = paymentService.findPaymentById(paymentId);
        return ResponseEntity.ok().body(listPayment);
    }

    /**
     * Method that lists all payments pending by range of days
     * 
     * @param firstDateString,  date start range
     * @param secondDateString, date finish range
     * @return List Payment, list of payments pending by range of days
     */
    @GetMapping("/listAllPaymentsByDayRange/{firstDateString}/{secondDateString}")
    public ResponseEntity<List<PaymentDto>> allPaymentsByDayRange(@PathVariable String firstDateString,
            @PathVariable String secondDateString) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        LocalDate localDate = LocalDate.parse(firstDateString, formatter);
        LocalDateTime firstDate = localDate.atStartOfDay();

        localDate = LocalDate.parse(secondDateString, formatter);
        LocalDateTime secondDate = localDate.atStartOfDay();

        List<PaymentDto> listPayment = paymentService.ListAllPaymentsByDayRange(firstDate, secondDate);
        return ResponseEntity.ok().body(listPayment);
    }

    /**
     * Method that lists all payments pending vigents and actives by current day
     * 
     * @return List Payment, list of payments pending by current day
     */
    @GetMapping("/listAllPaymentsByCurrentDay")
    public ResponseEntity<List<PaymentDto>> allPaymentsByCurrentDay() {
        List<PaymentDto> listPayment = paymentService.ListAllPaymentsByCurrentDay();
        return ResponseEntity.ok().body(listPayment);
    }

    /**
     * Method that deletes logic payment by id payment
     * 
     * @param idPayment, id payment for delete
     * @return Payment, payment deleted logic
     */
    @DeleteMapping("/deletePayment/{idPayment}")
    public ResponseEntity<PaymentDto> deletePayment(@PathVariable Long idPayment) {
        PaymentDto newPayment = paymentService.deletePayment(idPayment);
        return ResponseEntity.ok().body(newPayment);
    }

    @GetMapping("/idpayment/{idPayment}")
    public ResponseEntity<PaymentDto> fetchPaymentById(@PathVariable Long idPayment) {
        PaymentDto payment = paymentService.findPaymentById(idPayment);
        return ResponseEntity.ok().body(payment);
    }

    @PutMapping("/cancelPayment/{idPayment}")
    public ResponseEntity<PaymentDto> cancelPayphonePayment(@PathVariable Long idPayment) {

        PaymentDto paymentDto = paymentService.cancelPaymentById(idPayment);

        return ResponseEntity.ok().body(paymentDto);
    }

    @PostMapping("/confirmPayphone")
    public ResponseEntity<PayphoneConfirmationResDTO> confirmPayphonePayment(
            @Valid @RequestBody PayphoneTransactionDTO transaction) {

        PayphoneConfirmationResDTO confirmation = payphoneService.confirmTransaction(transaction);

        return ResponseEntity.ok().body(confirmation);

    }

}
