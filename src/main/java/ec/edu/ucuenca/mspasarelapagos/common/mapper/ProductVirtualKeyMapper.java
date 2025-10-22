package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateVirtualKeyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.NovaCourseBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseKeyBody;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.SubclassExhaustiveStrategy;
import org.mapstruct.SubclassMapping;

/**
 * Mapper for the entity Payment Coupon and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, subclassExhaustiveStrategy = SubclassExhaustiveStrategy.RUNTIME_EXCEPTION)
public interface ProductVirtualKeyMapper {
    /**
     * Convert payment coupon dto to entity
     * 
     * @param paymentCoupon payment coupon dto
     * @return payment coupon entity converted
     */
    @Mapping(target = "idProductKey", ignore = true)
    @Mapping(target = "allowBrokenEnrollment", ignore = true)
    @Mapping(target = "origin", ignore = true)
    @Mapping(target = "subOriginConfigs", ignore = true)
    ProductVirtualKeyEntity toEntity(CreateVirtualKeyDTO virtualKey);

    @SubclassMapping(source = NovaCourseBodyDTO.class, target = NovaCourseKeyBody.class)
    ProductVirtualKeyBody toKeyBody(ProductVirtualKeyBodyDTO body);

    @SubclassMapping(source = NovaCourseKeyBody.class, target = NovaCourseBodyDTO.class)
    ProductVirtualKeyBodyDTO toKeyBodyDTO(ProductVirtualKeyBody body);

}
