package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentMapper;
import ec.edu.ucuenca.mspasarelapagos.model.domain.Payment;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private static final Logger log= LoggerFactory.getLogger(PaymentServiceImpl.class);

    @Override
    public Payment createPayment(Payment payment) {
        PaymentEntity paymentEntity = paymentMapper.toEntity(payment);
        //log.info("SUCCESS CREATE PAYMENT "+payment.getPaymentId());
        return paymentMapper.entityTo(paymentRepository.save(paymentEntity));
    }
}
