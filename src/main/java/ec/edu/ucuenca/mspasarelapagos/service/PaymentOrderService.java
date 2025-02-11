package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.*;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;

import java.util.List;

public interface PaymentOrderService {
    PaymentOrderDto createPaymentOrder(CreatePayentOrderDTO paymentOrder);

    PaymentOrderEntity createPaymentOrderPacificoBank(List<PaymentEntity> payments, String id, String identification,
            String notificationEmail);

    PaymentOrderStatusDTO getStatusPaymentOrderByPublicCode(String publicCode);

    PaymentOrderEntity getPaymentOrderByPublicCode(String publicCode);

    PaymentOrderEntity getPaymentOrderById(Long paymentOrderId);

    List<PaymentOrderDto> findPaymentOrderByContinuingEducation(String identification);

    PaymentOrderDto paymentOrderTransferPending(PaymentOrderTransferPendingDto paymentOrderTransferPendingDto);

    PaymentOrderDto changeTypePlataformPay(Long idPaymentOrder, Long idTypePlataformPay);

    PaymentOrderDto completePaymentOrder(PaymentOrderCompleteDto paymentCompleteDto);

    PaymentOrderDto rejectPaymentOrder(RejectPaymentOrderDto rejectPayment);

    PaymentOrderDto cancelPaymentOrder(Long idPaymentOrder);
}
