package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.InvoiceDataDto;
import ec.edu.ucuenca.mspasarelapagos.service.InvoiceDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Service
@RestController
@RequiredArgsConstructor
@RequestMapping("/invoiceData")
public class InvoiceDataController {

    private final InvoiceDataService invoiceDataService;

    @PostMapping("/createInvoiceData")
    public ResponseEntity<InvoiceDataDto> createInvoiceData(@Valid @RequestBody InvoiceDataDto invoicesDataDto) {
        InvoiceDataDto newInvoicesData = invoiceDataService.createInvoiceData(invoicesDataDto);
        return ResponseEntity.ok().body(newInvoicesData);
    }
}
