package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderStatusDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;

public interface PaymentOrderService {
    PaymentOrderEntity createPaymentOrder(PaymentOrderEntity paymentOrderEntity);
    PaymentOrderStatusDTO getPaymentOrderByPublicCode(String publicCode);
}
