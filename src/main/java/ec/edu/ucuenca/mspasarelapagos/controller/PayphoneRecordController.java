package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PayphoneRecordDTO;
import ec.edu.ucuenca.mspasarelapagos.service.PayphoneRecordService;
import jakarta.ws.rs.QueryParam;
import lombok.RequiredArgsConstructor;

import java.util.List;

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
@RequestMapping("/payphone-record")
public class PayphoneRecordController {

    private final PayphoneRecordService payphoneRecordService;

    /**
     * @return coupon found
     */
    @GetMapping("/findByPaymentOrderIdAndStatus/{paymentOrderId}")
    public ResponseEntity<List<PayphoneRecordDTO>> findTransferByPaymnet(@PathVariable Long paymentOrderId,
            @QueryParam("status") String status) {
        List<PayphoneRecordDTO> recordDTO = payphoneRecordService
                .findRecordByPaymnetOrderIdAndStatus(paymentOrderId, status);
        return ResponseEntity.ok().body(recordDTO);
    }

    @PostMapping("/bulk/findByPaymentOrderIdAndStatus")
    public ResponseEntity<List<PayphoneRecordDTO>> bulkFindTransferByPaymnet(@RequestBody List<Long> paymentOrderList,
            @QueryParam("status") String status) {
        List<PayphoneRecordDTO> recordDTO = payphoneRecordService
                .bulkFindRecordByPaymnetOrderIdAndStatus(paymentOrderList, status);
        return ResponseEntity.ok().body(recordDTO);
    }

}
