package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderStatusDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;

public interface PaymentOrderService {
    PaymentOrderEntity createPaymentOrder(PaymentOrderEntity paymentOrderEntity);

    PaymentOrderStatusDTO getStatusPaymentOrderByPublicCode(String publicCode);

    PaymentOrderEntity getPaymentOrderByPublicCode(String publicCode);

    PaymentOrderEntity getPaymentOrderById(Long paymentOrderId);
}
