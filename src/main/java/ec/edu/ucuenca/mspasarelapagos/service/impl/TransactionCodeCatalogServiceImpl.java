package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.dto.TransactionCatalogDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.TransactionCodeCatalog;
import ec.edu.ucuenca.mspasarelapagos.repository.TransactionCodeCatalogRepository;
import ec.edu.ucuenca.mspasarelapagos.service.TransactionCodeCatalogService;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TransactionCodeCatalogServiceImpl implements TransactionCodeCatalogService {
    private final TransactionCodeCatalogRepository repository;

    @Override
    @Transactional
    public TransactionCodeCatalog create(TransactionCatalogDTO catalog) {
        String code = catalog.getCodeCatalog().toUpperCase();
        if (repository.existsByCatalogCode(code)) {
            throw new IllegalArgumentException("El código ya existe: " + code);
        }

        TransactionCodeCatalog newCatalog = new TransactionCodeCatalog();
        newCatalog.setCatalogCode(code);
        newCatalog.setDescription(catalog.getDescription());

        return repository.save(newCatalog);
    }

    @Override
    public List<TransactionCodeCatalog> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<TransactionCodeCatalog> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<TransactionCodeCatalog> findByCode(String codeCatalog) {
        return repository.findByCatalogCode(codeCatalog);
    }

    @Override
    @Transactional
    public TransactionCodeCatalog update(Long id, TransactionCatalogDTO updatedCatalog) {
        TransactionCodeCatalog existingCatalog = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada con ID: " + id));

        String code = updatedCatalog.getCodeCatalog().toUpperCase();
        if (!existingCatalog.getCatalogCode().equals(code) && repository.existsByCatalogCode(code)) {
            throw new IllegalArgumentException("El código ya existe: " + code);
        }

        existingCatalog.setCatalogCode(code);
        existingCatalog.setDescription(updatedCatalog.getDescription());
        return repository.save(existingCatalog);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Categoría no encontrada con ID: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public List<TransactionCodeCatalog> createBatch(List<TransactionCatalogDTO> catalogs) {
        // Validar que no haya códigos duplicados en la lista de entrada
        Set<String> codes = new HashSet<>();
        for (TransactionCatalogDTO dto : catalogs) {
            String code = dto.getCodeCatalog().toUpperCase();
            if (codes.contains(code)) {
                throw new IllegalArgumentException("Hay códigos duplicados en la lista de entrada: " + code);
            }
            codes.add(code);
        }

        // Verificar que ninguno de los códigos ya exista en la base de datos
        List<String> existingCodes = repository.findByCatalogCodeIn(codes.stream().toList())
                .stream()
                .map(TransactionCodeCatalog::getCatalogCode)
                .toList();

        if (!existingCodes.isEmpty()) {
            throw new IllegalArgumentException("Los siguientes códigos ya existen en la base de datos: " + existingCodes);
        }

        // Convertir DTOs a entidades
        List<TransactionCodeCatalog> entities = catalogs.stream()
                .map(dto -> {
                    TransactionCodeCatalog entity = new TransactionCodeCatalog();
                    entity.setCatalogCode(dto.getCodeCatalog().toUpperCase());
                    entity.setDescription(dto.getDescription());
                    return entity;
                })
                .toList();

        // Guardar todos los registros
        return repository.saveAll(entities);
    }

    @Override
    public List<TransactionCodeCatalog> findByCodeIn(List<String> codes) {
        return repository.findByCatalogCodeIn(codes);
    }
}
