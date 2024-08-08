package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentMapper;
import ec.edu.ucuenca.mspasarelapagos.model.domain.Payment;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;


@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private static final Logger log= LoggerFactory.getLogger(PaymentServiceImpl.class);

    @Override
    public Payment createPayment(Payment payment) {
        try {
            PaymentEntity paymentEntity = paymentMapper.toEntity(payment);
            DatosSession datosSession=new DatosSession();
            paymentEntity.setFechaCreacion(new Date());
            paymentEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            paymentEntity.setEstaActivo("S");
            log.info("SUCCESS CREATE PAYMENT "+payment.getTotalAmount());
            return paymentMapper.entityTo(paymentRepository.save(paymentEntity));
        }catch (UCuencaException e){
            throw new RuntimeException(e);
        }
    }
}
