package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.ConfigurationBannerPaymentOrdersMapper;
import ec.edu.ucuenca.mspasarelapagos.model.dto.BulkConfigurationBannerPaymentOrdersRequestDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ConfigurationBannerPaymentOrdersRequestDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ConfigurationBannerPaymentOrdersResponseDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ConfigurationBannerPaymentOrdersEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.ConfigurationBannerPaymentOrdersRepository;
import ec.edu.ucuenca.mspasarelapagos.service.ConfigurationBannerPaymentOrdersService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConfigurationBannerPaymentOrdersServiceImpl implements ConfigurationBannerPaymentOrdersService {
    private final ConfigurationBannerPaymentOrdersRepository repository;
    private final ConfigurationBannerPaymentOrdersMapper mapper;

    @Override
    public ConfigurationBannerPaymentOrdersResponseDTO create(ConfigurationBannerPaymentOrdersRequestDTO requestDTO) {
        ConfigurationBannerPaymentOrdersEntity entity = mapper.toEntity(requestDTO);
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public ConfigurationBannerPaymentOrdersResponseDTO getById(Long id) {
        ConfigurationBannerPaymentOrdersEntity entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Configuration not found with id: " + id));
        return mapper.toDto(entity);
    }

    @Override
    public List<ConfigurationBannerPaymentOrdersResponseDTO> getAll() {
        return repository.findAll().stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public ConfigurationBannerPaymentOrdersResponseDTO update(Long id, ConfigurationBannerPaymentOrdersRequestDTO requestDTO) {
        ConfigurationBannerPaymentOrdersEntity entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Configuration not found with id: " + id));
        mapper.updateEntityFromDto(requestDTO, entity);
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Configuration not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public List<ConfigurationBannerPaymentOrdersResponseDTO> findByTermCode(String termCode) {
        return repository.findByTermCode(termCode).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public List<ConfigurationBannerPaymentOrdersResponseDTO> findByOrderTypeCode(String orderTypeCode) {
        return repository.findByOrderTypeCode(orderTypeCode).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public List<ConfigurationBannerPaymentOrdersResponseDTO> findByProgramCode(String programCode) {
        return repository.findByProgramCode(programCode).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public List<ConfigurationBannerPaymentOrdersResponseDTO> createBulk(BulkConfigurationBannerPaymentOrdersRequestDTO bulkRequest) {
        // Convertir todos los DTOs a entidades
        List<ConfigurationBannerPaymentOrdersEntity> entities = bulkRequest.getConfigurations().stream()
                .map(mapper::toEntity)
                .toList();

        // Guardar todas las entidades
        List<ConfigurationBannerPaymentOrdersEntity> savedEntities = repository.saveAll(entities);

        // Convertir las entidades guardadas a DTOs de respuesta
        return savedEntities.stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public Optional<LocalDateTime> getMaxDateIfAfterNowByTermCode(String termCode) {
        ConfigurationBannerPaymentOrdersEntity paymentOrdersEntity = repository.findRecordWithMaxDatePaymentByTermCode(termCode);

        if (paymentOrdersEntity != null && paymentOrdersEntity.getMaximumDatePayment().isAfter(LocalDateTime.now())) {
            return Optional.of(
                paymentOrdersEntity.getMaximumDatePayment()
            );
        }

        return Optional.empty();
    }

}
