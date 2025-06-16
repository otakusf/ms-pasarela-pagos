// package ec.edu.ucuenca.mspasarelapagos.common.mapper;
//
// import java.util.List;
//
// import org.mapstruct.Mapper;
// import org.mapstruct.Mapping;
// import org.mapstruct.MappingConstants;
//
// import
// ec.edu.ucuenca.mspasarelapagos.model.entity.AutomaticDiscountConfigEntity;
//
// /**
// * Mapper for the entity Payment Coupon and its DTO ApiResDto.
// *
// * @author mayra.llanos
// * @version 1.0
// */
// @Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
// public interface AutomaticDiscountConfigMapper {
// /**
// * Convert payment coupon dto to entity
// *
// * @param paymentCoupon payment coupon dto
// * @return payment coupon entity converted
// */
// // ProductVirtualKeyEntity toEntity(CreateVirtualKeyDTO virtualKey);
//
// @Mapping(target = ".", source = "coupon.code")
// String toCouponCode(AutomaticDiscountConfigEntity configEntity);
//
// }
