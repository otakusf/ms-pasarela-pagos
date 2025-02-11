package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderStatusDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentOrderService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentOrderServiceImpl implements PaymentOrderService {
    private final PaymentOrderRepository paymentOrderRepository;

    @Override
    public PaymentOrderEntity createPaymentOrder(PaymentOrderEntity paymentOrderEntity) {
        return paymentOrderRepository.save(paymentOrderEntity);
    }

    @Override
    public PaymentOrderStatusDTO getStatusPaymentOrderByPublicCode(String publicCode) {
        return paymentOrderRepository.findByPublicCode(publicCode)
                .map(order -> new PaymentOrderStatusDTO(order.getPublicCode(), order.getPaymentOrderStatus()))
                .orElseThrow(
                        () -> new EntityNotFoundException("Payment Order not found with publicCode: " + publicCode));
    }

    @Override
    public PaymentOrderEntity getPaymentOrderByPublicCode(String paymentOrderId) {
        return paymentOrderRepository.findByPublicCode(paymentOrderId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Payment Order not found with publicCode: " + paymentOrderId));
    }

    @Override
    public PaymentOrderEntity getPaymentOrderById(Long paymentOrderId) {
        return paymentOrderRepository.findById(paymentOrderId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Payment Order not found with publicCode: " + paymentOrderId));
    }

}
