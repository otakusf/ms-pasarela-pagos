package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.*;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/paymentOrder")
@Validated
public class PaymentOrderController {
    private final PaymentOrderService paymentOrderService;

    @GetMapping("/findContinuingEducationPaymentOrder/{identification}")
    public ResponseEntity<List<PaymentOrderDto>> findContinuingEducationPaymentOrder(
            @PathVariable String identification) {
        List<PaymentOrderDto> paymentOrders = paymentOrderService.findPaymentOrderByContinuingEducation(identification);
        return ResponseEntity.ok(paymentOrders);
    }

    @PostMapping("/createPaymentOrder")
    public ResponseEntity<PaymentOrderDto> createPaymentOrder(@Valid @RequestBody CreatePayentOrderDTO paymentOrder) {
        PaymentOrderDto newPaymentOrder = paymentOrderService.createPaymentOrder(paymentOrder);
        return ResponseEntity.ok(newPaymentOrder);
    }

    @PutMapping("/changeTypePlataformPay/{idPaymentOrder}/{idTypePlataformPay}")
    public ResponseEntity<PaymentOrderDto> changeTypePlataformPay(@PathVariable Long idPaymentOrder,
            @PathVariable Long idTypePlataformPay) {
        PaymentOrderDto updatedPaymentOrder = paymentOrderService.changeTypePlataformPay(idPaymentOrder,
                idTypePlataformPay);
        return ResponseEntity.ok(updatedPaymentOrder);
    }

    @PutMapping("/transferPaymentPending")
    public ResponseEntity<PaymentOrderDto> transferPaymentPending(
            @Valid @RequestBody PaymentOrderTransferPendingDto paymentTransferPendingDto) {
        PaymentOrderDto updatedPaymentOrder = paymentOrderService
                .paymentOrderTransferPending(paymentTransferPendingDto);
        return ResponseEntity.ok(updatedPaymentOrder);
    }

    @GetMapping("/status/{publicCode}")
    public ResponseEntity<PaymentOrderStatusDTO> getStatusPaymentOrderByPublicCode(@PathVariable String publicCode) {
        PaymentOrderStatusDTO status = paymentOrderService.getStatusPaymentOrderByPublicCode(publicCode);
        return ResponseEntity.ok(status);
    }

    @PutMapping("/completePaymentOrder")
    public ResponseEntity<PaymentOrderDto> completePaymentOrder(
            @Valid @RequestBody PaymentOrderCompleteDto paymentCompleteDto) {
        PaymentOrderDto completedPaymentOrder = paymentOrderService.completePaymentOrder(paymentCompleteDto);
        return ResponseEntity.ok(completedPaymentOrder);
    }

    @PutMapping("/rejectPaymentOrder")
    public ResponseEntity<PaymentOrderDto> rejectPaymentOrder(@Valid @RequestBody RejectPaymentOrderDto rejectPayment) {
        PaymentOrderDto rejectedPaymentOrder = paymentOrderService.rejectPaymentOrder(rejectPayment);
        return ResponseEntity.ok(rejectedPaymentOrder);
    }

    @PutMapping("/cancelPaymentOrder/{idPaymentOrder}")
    public ResponseEntity<PaymentOrderDto> cancelPaymentOrder(@PathVariable Long idPaymentOrder) {
        PaymentOrderDto canceledPaymentOrder = paymentOrderService.cancelPaymentOrder(idPaymentOrder);
        return ResponseEntity.ok(canceledPaymentOrder);
    }

    @PostMapping("/onAppelPaymentOrder")
    public ResponseEntity<PaymentOrderDto> onAppelPaymentOrder(
            @Valid @RequestBody OnAppelPaymentOrderDto onAppelPaymentOrderDto) {
        PaymentOrderDto onAppelOrder = paymentOrderService.onAppelPaymentOrder(onAppelPaymentOrderDto);
        return ResponseEntity.ok(onAppelOrder);
    }

    @GetMapping("/listByIdentification/{identification}")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByIdentification(
            @PathVariable String identification) {
        List<PaymentOrderDto> paymentOrders = paymentOrderService.listAllPaymentOrderByIdentification(identification);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/listByIdentificationAndStatus/{identification}/{status}")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByIdentificationAndStatus(
            @PathVariable String identification, @PathVariable PaymentOrderStatus status) {
        List<PaymentOrderDto> paymentOrders = paymentOrderService
                .listAllPaymentOrderByIdentificationAndStatus(identification, status);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/listByStatus/{status}")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByStatus(@PathVariable PaymentOrderStatus status) {
        List<PaymentOrderDto> paymentOrders = paymentOrderService.listAllPaymentOrderByStatus(status);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/listByDayRange")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByDayRange(@RequestParam LocalDateTime start,
            @RequestParam LocalDateTime end) {
        List<PaymentOrderDto> paymentOrders = paymentOrderService.listAllPaymentOrderByDayRange(start, end);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/listByDayRangeAndStatus")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByDayRangeAndStatus(
            @RequestParam LocalDateTime start, @RequestParam LocalDateTime end,
            @RequestParam PaymentOrderStatus status) {
        List<PaymentOrderDto> paymentOrders = paymentOrderService.listAllPaymentOrderByDayRangeAndStatus(start, end,
                status);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/listByDayRangeAndIdentification")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByDayRangeAndIdentification(
            @RequestParam LocalDateTime start, @RequestParam LocalDateTime end, @RequestParam String identification) {
        List<PaymentOrderDto> paymentOrders = paymentOrderService.listAllPaymentOrderByDayRangeAndIdentification(start,
                end, identification);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/listByDayRangeAndIdentificationAndStatus")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByDayRangeAndIdentificationAndStatus(
            @RequestParam LocalDateTime start, @RequestParam LocalDateTime end, @RequestParam String identification,
            @RequestParam PaymentOrderStatus status) {
        List<PaymentOrderDto> paymentOrders = paymentOrderService
                .listAllPaymentOrderByDayRangeAndIdentificationAndStatus(start, end, identification, status);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/listByDayRangeAndStatusAndTypePlataformPay")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByDayRangeAndStatusAndTypePlataformPay(
            @RequestParam LocalDateTime start, @RequestParam LocalDateTime end, @RequestParam PaymentOrderStatus status,
            @RequestParam Long idTypePlataformPay) {
        List<PaymentOrderDto> paymentOrders = paymentOrderService
                .listAllPaymentOrderByDayRangeAndStatusAndTypePlataformPay(start, end, status, idTypePlataformPay);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/listByDayRangeAndIdentificationAndStatusAndTypePlataformPay")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByDayRangeAndIdentificationAndStatusAndTypePlataformPay(
            @RequestParam LocalDateTime start, @RequestParam LocalDateTime end, @RequestParam String identification,
            @RequestParam PaymentOrderStatus status, @RequestParam Long idTypePlataformPay) {
        List<PaymentOrderDto> paymentOrders = paymentOrderService
                .listAllPaymentOrderByDayRangeAndIdentificationAndStatusAndTypePlataformPay(start, end, identification,
                        status, idTypePlataformPay);
        return ResponseEntity.ok(paymentOrders);
    }
}
