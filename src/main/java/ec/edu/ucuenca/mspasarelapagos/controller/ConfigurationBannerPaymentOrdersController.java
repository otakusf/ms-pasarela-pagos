package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.BulkConfigurationBannerPaymentOrdersRequestDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ConfigurationBannerPaymentOrdersRequestDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ConfigurationBannerPaymentOrdersResponseDTO;
import ec.edu.ucuenca.mspasarelapagos.service.ConfigurationBannerPaymentOrdersService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;


import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/configuration-banner-payment-orders")
@RequiredArgsConstructor
public class ConfigurationBannerPaymentOrdersController {

    private final ConfigurationBannerPaymentOrdersService service;

    @PostMapping
    public ResponseEntity<ConfigurationBannerPaymentOrdersResponseDTO> create(
            @RequestBody ConfigurationBannerPaymentOrdersRequestDTO requestDTO) {
        ConfigurationBannerPaymentOrdersResponseDTO responseDTO = service.create(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConfigurationBannerPaymentOrdersResponseDTO> getById(@PathVariable Long id) {
        ConfigurationBannerPaymentOrdersResponseDTO responseDTO = service.getById(id);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<ConfigurationBannerPaymentOrdersResponseDTO>> getAll() {
        List<ConfigurationBannerPaymentOrdersResponseDTO> responseDTOs = service.getAll();
        return ResponseEntity.ok(responseDTOs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ConfigurationBannerPaymentOrdersResponseDTO> update(
            @PathVariable Long id,
            @RequestBody ConfigurationBannerPaymentOrdersRequestDTO requestDTO) {
        ConfigurationBannerPaymentOrdersResponseDTO responseDTO = service.update(id, requestDTO);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Endpoints adicionales para búsqueda por campos específicos
    @GetMapping("/term/{termCode}")
    public ResponseEntity<List<ConfigurationBannerPaymentOrdersResponseDTO>> findByTermCode(@PathVariable String termCode) {
        List<ConfigurationBannerPaymentOrdersResponseDTO> responseDTOs = service.findByTermCode(termCode);
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/order-type/{orderTypeCode}")
    public ResponseEntity<List<ConfigurationBannerPaymentOrdersResponseDTO>> findByOrderTypeCode(
            @PathVariable String orderTypeCode) {
        List<ConfigurationBannerPaymentOrdersResponseDTO> responseDTOs = service.findByOrderTypeCode(orderTypeCode);
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/program/{programCode}")
    public ResponseEntity<List<ConfigurationBannerPaymentOrdersResponseDTO>> findByProgramCode(
            @PathVariable String programCode) {
        List<ConfigurationBannerPaymentOrdersResponseDTO> responseDTOs = service.findByProgramCode(programCode);
        return ResponseEntity.ok(responseDTOs);
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<ConfigurationBannerPaymentOrdersResponseDTO>> createBulk(
            @Valid @RequestBody BulkConfigurationBannerPaymentOrdersRequestDTO bulkRequest) {

        List<ConfigurationBannerPaymentOrdersResponseDTO> responseDTOs = service.createBulk(bulkRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTOs);
    }
}
