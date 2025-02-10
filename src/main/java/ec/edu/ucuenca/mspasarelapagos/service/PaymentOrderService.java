package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreatePayentOrderDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderStatusDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderTransferPendingDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;

import java.util.List;

public interface PaymentOrderService {
    PaymentOrderEntity createPaymentOrder(CreatePayentOrderDTO paymentOrder);
    PaymentOrderEntity createPaymentOrderPacificoBank(List<PaymentEntity> payments, String id, String identification, String notificationEmail);
    PaymentOrderStatusDTO getStatusPaymentOrderByPublicCode(String publicCode);
    PaymentOrderEntity getPaymentOrderByPublicCode(String paymentOrderId);
    List<PaymentOrderEntity> getPaymentOrderByContinuingEducation(String identification);
    PaymentOrderEntity paymentOrderTransferPending(PaymentOrderTransferPendingDto paymentOrderTransferPendingDto);
}
