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

@RestController
@RequiredArgsConstructor
@RequestMapping("/billData")
public class BillDataController {

    private final BillDataService billDataService;

    @PostMapping("/createBillData")
    public ResponseEntity<BillDataDto> createBillData(@Valid @RequestBody BillDataCreateDto billDataDto) {
        BillDataDto newBillsData = billDataService.createBillData(billDataDto);
        return ResponseEntity.ok().body(newBillsData);
    }

    @PutMapping("/updateBillData")
    public ResponseEntity<BillDataDto> updateBillData(@Valid @RequestBody BillDataCreateDto billDataDto) {
        BillDataDto newBillsData = billDataService.updateBillData(billDataDto);
        return ResponseEntity.ok().body(newBillsData);
    }

    @GetMapping("/findBillDataByIdPayment/{idPayment}")
    public ResponseEntity<BillDataDto> findBillData(@Valid @PathVariable Long idPayment) {
        BillDataDto newBillsData = billDataService.findByIdBillData(idPayment);
        return ResponseEntity.ok().body(newBillsData);
    }
}
