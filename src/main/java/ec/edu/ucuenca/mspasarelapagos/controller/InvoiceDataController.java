package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.InvoiceDataCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.InvoiceDataDto;
import ec.edu.ucuenca.mspasarelapagos.service.InvoiceDataService;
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
@RequestMapping("/invoiceData")
public class InvoiceDataController {

    private final InvoiceDataService invoiceDataService;

    @PostMapping("/createInvoiceData")
    public ResponseEntity<InvoiceDataDto> createInvoiceData(@Valid @RequestBody InvoiceDataCreateDto invoiceDataDto) {
        InvoiceDataDto newInvoicesData = invoiceDataService.createInvoiceData(invoiceDataDto);
        return ResponseEntity.ok().body(newInvoicesData);
    }

    @PutMapping("/updateInvoiceData")
    public ResponseEntity<InvoiceDataDto> updateInvoiceData(@Valid @RequestBody InvoiceDataCreateDto invoiceDataDto) {
        InvoiceDataDto newInvoicesData = invoiceDataService.updateInvoiceData(invoiceDataDto);
        return ResponseEntity.ok().body(newInvoicesData);
    }

    @GetMapping("/findInvoiceDataByIdPayment/{idPayment}")
    public ResponseEntity<InvoiceDataDto> findInvoiceData(@Valid @PathVariable Long idPayment) {
        InvoiceDataDto newInvoicesData = invoiceDataService.findByIdInvoiceData(idPayment);
        return ResponseEntity.ok().body(newInvoicesData);
    }
}
