package ec.edu.ucuenca.mspasarelapagos.common.mapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransferDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentTransferEntity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Mapper for the entity Payment Coupon and its DTO ApiResDto.
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentTransferMapper {
    /**
     * Convert payment coupon dto to entity
     * 
     * @param paymentCoupon payment coupon dto
     * @return payment coupon entity converted
     */
    PaymentTransferEntity toEntity(PaymentTransferDto paymentTransfer);

    /**
     * Convert payment coupon entity to dto
     * 
     * @param paymentCouponEntity payment coupon entity
     * @return payment coupon dto converted
     */
    @Mapping(source = "bank.idBankAccount", target = "bankAccountId")
    @Mapping(source = "paymentOrder.idPaymentOrder", target = "paymentOrderId")
    PaymentTransferDto entityTo(PaymentTransferEntity paymentTransferEntity);
}
