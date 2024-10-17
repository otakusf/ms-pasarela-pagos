package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.InvoiceDataCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.InvoiceDataDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.InvoiceDataEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface InvoiceDataMapper {
    InvoiceDataDto entityTo(InvoiceDataEntity invoiceDataEntity);

    InvoiceDataEntity toEntity(InvoiceDataCreateDto invoicesDataDto);
}
