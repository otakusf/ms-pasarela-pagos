package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentOrderService;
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
}
