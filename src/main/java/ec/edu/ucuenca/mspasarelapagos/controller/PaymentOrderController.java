package ec.edu.ucuenca.mspasarelapagos.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreatePayentOrderDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.OnAppelPaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderCompleteDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderStatusDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderTransferPendingDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransferDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.RejectPaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentOrderService;
import ec.edu.ucuenca.mspasarelapagos.service.PayphoneService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.payphone.dto.PayphoneConfirmationResDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.payphone.dto.PayphoneTransactionDTO;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreatePayentOrderDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.OnAppelPaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderCompleteDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderStatusDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderTransferPendingDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransferDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.RejectPaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentOrderService;
import ec.edu.ucuenca.mspasarelapagos.service.PayphoneService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.payphone.dto.PayphoneConfirmationResDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.payphone.dto.PayphoneTransactionDTO;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/paymentOrder")
@Validated
public class PaymentOrderController {
    private final PaymentOrderService paymentOrderService;
    private final PayphoneService payphoneService;

    @GetMapping("/findContinuingEducationPaymentOrder/{identification}")
    public ResponseEntity<List<PaymentOrderDto>> findContinuingEducationPaymentOrder(
            @PathVariable String identification) {
        List<PaymentOrderDto> paymentOrders = paymentOrderService.findPaymentOrderByContinuingEducation(identification);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/findContinuingEducationPaymentOrderByPaymentId/{paymentId}")
    public ResponseEntity<PaymentOrderDto> findContinuingEducationPaymentOrderByProductId(
            @PathVariable Long paymentId) {
        PaymentOrderDto paymentOrder = paymentOrderService
                .findPaymentOrderContinuingEducationByPaymentId(paymentId);
        return ResponseEntity.ok(paymentOrder);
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

    @PutMapping(value = "/transferPaymentOrderPending", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PaymentOrderDto> transferPaymentPending(
            @RequestParam("idPaymentOrder") Long idPaymentOrder,
            @RequestParam("bankAccountId") Long bankAccountId,
            @RequestParam("paymentReason") String paymentReason,
            @RequestParam("referenceNumber") String referenceNumber,
            @RequestParam("transferDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime transferDate,
            @RequestParam("uploadDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime uploadDate,
            @RequestParam("originAccountNumber") String originAccountNumber,
            @RequestParam("accountHolder") String accountHolder,
            @RequestPart("fileImage") MultipartFile fileImage) {
        PaymentTransferDto paymentTransferDto = new PaymentTransferDto(idPaymentOrder, bankAccountId, paymentReason,
                referenceNumber, transferDate, "", uploadDate, originAccountNumber, accountHolder);
        PaymentOrderTransferPendingDto paymentTransferPendingDto = new PaymentOrderTransferPendingDto();
        paymentTransferPendingDto.setFileImage(fileImage);
        paymentTransferPendingDto.setIdPaymentOrder(idPaymentOrder);

        PaymentOrderDto updatedPaymentOrder = paymentOrderService.paymentOrderTransferPending(paymentTransferPendingDto,
                paymentTransferDto);
        return ResponseEntity.ok(updatedPaymentOrder);
    }

    @PostMapping(value = "/setAppealUnderReview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PaymentOrderDto> setAppealUnderReview(
            @RequestParam("idPaymentOrder") Long idPaymentOrder,
            @RequestPart("fileImage") MultipartFile fileImage) {
        PaymentOrderDto updatedPaymentOrder = paymentOrderService.setAppealUnderReview(idPaymentOrder, fileImage);
        return ResponseEntity.ok(updatedPaymentOrder);
    }

    @GetMapping("/status/{publicCode}")
    public ResponseEntity<PaymentOrderStatusDTO> getStatusPaymentOrderByPublicCode(@PathVariable String publicCode) {
        PaymentOrderStatusDTO status = paymentOrderService.getStatusPaymentOrderByPublicCode(publicCode);
        return ResponseEntity.ok(status);
    }

    @PutMapping("/completePaymentOrder")
    public ResponseEntity<PaymentOrderDto> completePaymentOrder(
            @Valid @RequestBody PaymentOrderCompleteDto paymentCompleteDto) throws UCuencaException {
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

    @PutMapping("/onAppelPaymentOrder")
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
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByDayRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date end) {

        List<PaymentOrderDto> paymentOrders = paymentOrderService.listAllPaymentOrderByDayRange(start, end);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/listByDayRangeAndStatus")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByDayRangeAndStatus(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date end,
            @RequestParam(required = false) Long origin,
            @RequestParam List<PaymentOrderStatus> status) {

        List<PaymentOrderDto> paymentOrders = paymentOrderService.listAllPaymentOrderByDayRangeAndStatus(start, end,
                status, origin);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/download-report")
    public ResponseEntity<ByteArrayResource> downloadPaymentsReport(
            @RequestParam(required = false) List<String> paymentStatus,
            @RequestParam(required = false) Long idPlatformPay,
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date endDate,
            @RequestParam(required = false) Long origin,
            @RequestParam(required = false, defaultValue = "generalPayments") String type,
            @RequestParam(required = false) boolean includeJSON)
            throws IOException {

        // Convert Date to LocalDate
        LocalDate localDate = endDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        // Add one day
        LocalDate nextDay = localDate.plusDays(1);

        // Convert back to Date (if needed)
        Date newEndDate = Date.from(nextDay.atStartOfDay(ZoneId.systemDefault()).toInstant());
        byte[] excelBytes = paymentOrderService.generateExcelReport(paymentStatus, idPlatformPay, startDate,
                newEndDate, origin, type, includeJSON);

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=payments_report.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new ByteArrayResource(excelBytes));
    }

    @GetMapping("/listByDayRangeAndIdentification")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByDayRangeAndIdentification(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date end,
            @RequestParam String identification) {

        List<PaymentOrderDto> paymentOrders = paymentOrderService.listAllPaymentOrderByDayRangeAndIdentification(start,
                end, identification);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/listByDayRangeAndIdentificationAndStatus")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByDayRangeAndIdentificationAndStatus(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date end,
            @RequestParam String identification,
            @RequestParam PaymentOrderStatus status) {

        List<PaymentOrderDto> paymentOrders = paymentOrderService
                .listAllPaymentOrderByDayRangeAndIdentificationAndStatus(start, end, identification, status);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/listByDayRangeAndStatusAndTypePlataformPay")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByDayRangeAndStatusAndTypePlataformPay(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date end,
            @RequestParam PaymentOrderStatus status,
            @RequestParam Long idTypePlataformPay) {

        List<PaymentOrderDto> paymentOrders = paymentOrderService
                .listAllPaymentOrderByDayRangeAndStatusAndTypePlataformPay(start, end, status, idTypePlataformPay);
        return ResponseEntity.ok(paymentOrders);
    }

    @GetMapping("/listByDayRangeAndIdentificationAndStatusAndTypePlataformPay")
    public ResponseEntity<List<PaymentOrderDto>> listAllPaymentOrderByDayRangeAndIdentificationAndStatusAndTypePlataformPay(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Date end,
            @RequestParam String identification,
            @RequestParam PaymentOrderStatus status,
            @RequestParam Long idTypePlataformPay) {

        List<PaymentOrderDto> paymentOrders = paymentOrderService
                .listAllPaymentOrderByDayRangeAndIdentificationAndStatusAndTypePlataformPay(start, end, identification,
                        status, idTypePlataformPay);
        return ResponseEntity.ok(paymentOrders);
    }

    @PostMapping("/completePayphonePaymentOrder")
    public ResponseEntity<PaymentOrderDto> completePayphonePaymentOrder(
            @Valid @RequestBody PayphoneTransactionDTO transaction) throws UCuencaException {

        PayphoneConfirmationResDTO confirmation = payphoneService.confirmTransaction(transaction);
        // After confirmation payphone wont reverse the payment so we better make damn
        // sure that the payment will go through
        // NOTE 26/05/2025 : For some reason the payment was completed but te payment
        // method wasnt set. Hence we added this just to be sure that the method is
        // correct.
        // NOTE: Payphone should allways have platform id 2
        paymentOrderService.changeTypePlataformPay(transaction.getOrderId(), 2L);

        PaymentOrderCompleteDto complete = PaymentOrderCompleteDto.builder().idPaymentOrder(transaction.getOrderId())
                .publicCode(transaction.getClientTxId()).build();
        PaymentOrderDto completedPaymentOrder = paymentOrderService.completePaymentOrder(complete);

        return ResponseEntity.ok().body(completedPaymentOrder);

    }

    @PostMapping("/confirmPayphone")
    public ResponseEntity<PayphoneConfirmationResDTO> confirmPayphonePayment(
            @Valid @RequestBody PayphoneTransactionDTO transaction) {

        PayphoneConfirmationResDTO confirmation = payphoneService.confirmTransaction(transaction);

        return ResponseEntity.ok().body(confirmation);

    }

    @PutMapping("/payphone/complete")
    public ResponseEntity<PayphoneConfirmationResDTO> completePayphonePayment(
            @Valid @RequestBody PayphoneTransactionDTO transaction) {

        PayphoneConfirmationResDTO confirmation = payphoneService.confirmTransaction(transaction);

        return ResponseEntity.ok().body(confirmation);

    }

    @GetMapping("/id/{paymentOrderId}")
    public ResponseEntity<PaymentOrderDto> paymentDetailsByPaymentId(@PathVariable Long paymentOrderId) {
        PaymentOrderDto order = paymentOrderService.getPaymentDtoOrderById(paymentOrderId);
        return ResponseEntity.ok().body(order);
    }

    @GetMapping("/public-code/{publicCode}")
    public ResponseEntity<PaymentOrderDto> paymentDetailsByPaymentId(@PathVariable String publicCode) {
        PaymentOrderDto order = paymentOrderService.getPaymentDtoOrderByPublicCode(publicCode);
        return ResponseEntity.ok().body(order);
    }

}
