package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransactionDetailsDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransactionDetailsEntity;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentTransactionDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@RestController
@RequestMapping("/payment-transaction-details")
@RequiredArgsConstructor
public class PaymentTransactionDetailsController {

    private final PaymentTransactionDetailsService service;

    @PostMapping
    public ResponseEntity<PaymentTransactionDetailsEntity> create(@RequestBody PaymentTransactionDetailsDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @GetMapping
    public ResponseEntity<List<PaymentTransactionDetailsEntity>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentTransactionDetailsEntity> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<PaymentTransactionDetailsEntity> findByCode(@PathVariable String code) {
        return service.findByCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/catalog/{catalogCode}")
    public ResponseEntity<List<PaymentTransactionDetailsEntity>> findByCatalog(@PathVariable String catalogCode) {
        return ResponseEntity.ok(service.findByCatalog(catalogCode));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaymentTransactionDetailsEntity> update(
            @PathVariable Long id,
            @RequestBody PaymentTransactionDetailsDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/batch")
    public ResponseEntity<List<PaymentTransactionDetailsEntity>> createBatch(
            @RequestBody List<PaymentTransactionDetailsDto> dtos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createBatch(dtos));
    }
}
