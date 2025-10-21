package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.TransactionCatalogDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.TransactionCodeCatalog;
import ec.edu.ucuenca.mspasarelapagos.service.TransactionCodeCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RestController
@RequestMapping("/transaction-codes")
@RequiredArgsConstructor
public class TransactionCodeCatalogController {

    private final TransactionCodeCatalogService service;

    // CREATE
    @PostMapping
    public ResponseEntity<TransactionCodeCatalog> create(@RequestBody TransactionCatalogDTO catalog) {
        return ResponseEntity.ok(service.create(catalog));
    }

    // READ (Todos)
    @GetMapping
    public ResponseEntity<List<TransactionCodeCatalog>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // READ (Por ID)
    @GetMapping("/{id}")
    public ResponseEntity<TransactionCodeCatalog> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // READ (Por código)
    @GetMapping("/by-code/{codeCatalog}")
    public ResponseEntity<TransactionCodeCatalog> findByCode(@PathVariable String codeCatalog) {
        return service.findByCode(codeCatalog)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<TransactionCodeCatalog> update(
            @PathVariable Long id,
            @RequestBody TransactionCatalogDTO updatedCatalog
    ) {
        return ResponseEntity.ok(service.update(id, updatedCatalog));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/batch")
    public ResponseEntity<List<TransactionCodeCatalog>> createBatch(@RequestBody List<TransactionCatalogDTO> catalogs) {
        return ResponseEntity.ok(service.createBatch(catalogs));
    }
}