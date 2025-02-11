package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataDto;
import ec.edu.ucuenca.mspasarelapagos.service.BillDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class BillDataService controller by different process crud by bill data
 * 
 * @author mayra.llanos
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/billData")
public class BillDataController {

    private final BillDataService billDataService;

    /**
     * Method to creates data of bill by object create payment
     * 
     * @param billDataCreateDto object with atributes necesary by create data bill
     * @return BillDataDto
     */
    @PostMapping("/createBillData")
    public ResponseEntity<BillDataDto> createBillData(@Valid @RequestBody BillDataCreateDto billDataCreateDto) {
        BillDataDto newBillsData = billDataService.createBillData(billDataCreateDto);
        return ResponseEntity.ok().body(newBillsData);
    }

    /**
     * Method to updates data of bill by object create payment
     * 
     * @param billDataCreateDto with atributes necesary by update data bill
     * @return BillDataDto
     */
    @PutMapping("/updateBillData")
    public ResponseEntity<BillDataDto> updateBillData(@Valid @RequestBody BillDataCreateDto billDataCreateDto) {
        BillDataDto newBillsData = billDataService.updateBillData(billDataCreateDto);
        return ResponseEntity.ok().body(newBillsData);
    }

    /**
     * Method to searches data of bill by id payment
     * 
     * @param idPayment
     * @return BillDataDto with data of bill
     */
    @GetMapping("/findBillDataByIdPayment/{idPayment}")
    public ResponseEntity<BillDataDto> findBillData(@Valid @PathVariable Long idPayment) {
        BillDataDto newBillsData = billDataService.findByIdPaymentOrder(idPayment);
        return ResponseEntity.ok().body(newBillsData);
    }
}
