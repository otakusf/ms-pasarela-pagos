package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.BulkConfigurationBannerPaymentOrdersRequestDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ConfigurationBannerPaymentOrdersRequestDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ConfigurationBannerPaymentOrdersResponseDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ConfigurationBannerPaymentOrdersService {
    ConfigurationBannerPaymentOrdersResponseDTO create(ConfigurationBannerPaymentOrdersRequestDTO requestDTO);
    ConfigurationBannerPaymentOrdersResponseDTO getById(Long id);
    List<ConfigurationBannerPaymentOrdersResponseDTO> getAll();
    ConfigurationBannerPaymentOrdersResponseDTO update(Long id, ConfigurationBannerPaymentOrdersRequestDTO requestDTO);
    void delete(Long id);
    List<ConfigurationBannerPaymentOrdersResponseDTO> findByTermCode(String termCode);
    List<ConfigurationBannerPaymentOrdersResponseDTO> findByOrderTypeCode(String orderTypeCode);
    List<ConfigurationBannerPaymentOrdersResponseDTO> findByProgramCode(String programCode);
    List<ConfigurationBannerPaymentOrdersResponseDTO> createBulk(BulkConfigurationBannerPaymentOrdersRequestDTO bulkRequest);
    Optional<LocalDateTime> getMaxDateIfAfterNowByTermCode(String termCode);
}
