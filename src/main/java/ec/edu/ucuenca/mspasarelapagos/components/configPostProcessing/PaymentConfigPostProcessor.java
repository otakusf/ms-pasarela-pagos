package ec.edu.ucuenca.mspasarelapagos.components.configPostProcessing;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import ec.edu.ucuenca.util.exception.UCuencaException;

public interface PaymentConfigPostProcessor {

    PaymentConfigurationEnum getConfigType();

    PaymentDto process(PaymentEntity paymentEntity,
                       PaymentCouponEntity paymentCouponEntity,
                       String payphoneTransactionId,
                       BillDataEntity billData,
                       DatosSession datosSession) throws UCuencaException;

    default PaymentDto changeStatusPayment(PaymentEntity paymentEntity,
                                           PaymentCouponEntity paymentCouponEntity,
                                           String payphoneTransactionId,
                                           BillDataEntity billData,
                                           DatosSession datosSession) {
        throw new UnsupportedOperationException("ChangeStatus not supported for config: " + getConfigType());
    }
}


