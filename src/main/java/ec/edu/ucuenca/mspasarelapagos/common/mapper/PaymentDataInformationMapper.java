package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDataInformationDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface PaymentDataInformationMapper {

    PaymentDataInformationMapper INSTANCE = Mappers.getMapper(PaymentDataInformationMapper.class);

    @Mapping(source = "publicCode", target = "paymentId")
    @Mapping(source = "totalAmount", target = "amount")
    @Mapping(source = "vigent", target = "maxPaymentDate")
    @Mapping(source = "productName", target = "reasonPayment")
    PaymentDataInformationDTO toPaymentDataInformationDTO(PaymentEntity paymentDto);

    List<PaymentDataInformationDTO> toPaymentDataInformationDTOList(List<PaymentEntity> paymentDtoList);
}