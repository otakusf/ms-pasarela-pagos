package ec.edu.ucuenca.mspasarelapagos.common.mapper;


import ec.edu.ucuenca.mspasarelapagos.model.dto.ConfigurationBannerPaymentOrdersRequestDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ConfigurationBannerPaymentOrdersResponseDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ConfigurationBannerPaymentOrdersEntity;
import org.springframework.stereotype.Component;

@Component
public class ConfigurationBannerPaymentOrdersMapper {

    public ConfigurationBannerPaymentOrdersResponseDTO toDto(ConfigurationBannerPaymentOrdersEntity entity) {
        return ConfigurationBannerPaymentOrdersResponseDTO.builder()
                .id(entity.getId())
                .termCode(entity.getTermCode())
                .orderTypeCode(entity.getOrderTypeCode())
                .programCode(entity.getProgramCode())
                .maximumDatePayment(entity.getMaximumDatePayment())
                .build();
    }

    public ConfigurationBannerPaymentOrdersEntity toEntity(ConfigurationBannerPaymentOrdersRequestDTO dto) {
        return ConfigurationBannerPaymentOrdersEntity.builder()
                .termCode(dto.getTermCode())
                .orderTypeCode(dto.getOrderTypeCode())
                .programCode(dto.getProgramCode())
                .maximumDatePayment(dto.getMaximumDatePayment())
                .build();
    }

    public void updateEntityFromDto(ConfigurationBannerPaymentOrdersRequestDTO dto,
                                    ConfigurationBannerPaymentOrdersEntity entity) {
        entity.setTermCode(dto.getTermCode());
        entity.setOrderTypeCode(dto.getOrderTypeCode());
        entity.setProgramCode(dto.getProgramCode());
        entity.setMaximumDatePayment(dto.getMaximumDatePayment());
    }
}