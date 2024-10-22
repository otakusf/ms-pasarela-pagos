package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BillDataMapper {
    BillDataDto entityTo(BillDataEntity billDataEntity);

    BillDataEntity toEntity(BillDataCreateDto billsDataDto);
}
