package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentStatusMapper;
import ec.edu.ucuenca.mspasarelapagos.model.domain.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentStatusEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentStatusRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentStatusService;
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
public class PaymentStatusServiceImpl implements PaymentStatusService {

    private final PaymentStatusRepository paymentStatusRepository;
    private final PaymentStatusMapper paymentStatusMapper;
    private static final Logger log= LoggerFactory.getLogger(PaymentStatusServiceImpl.class);

    @Override
    public PaymentStatus createPaymentStatus(PaymentStatus paymentStatus) {
        try {
            PaymentStatusEntity paymentStatusEntity=paymentStatusMapper.toEntity(paymentStatus);
            DatosSession datosSession=new DatosSession();
            paymentStatusEntity.setFechaCreacion(new Date());
            paymentStatusEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            paymentStatusEntity.setEstaActivo("S");
            log.info("SUCCESS CREATE PAYMENT STATUS "+paymentStatus.getStatusName());
            return paymentStatusMapper.entityTo(paymentStatusRepository.save(paymentStatusEntity));
        }catch (UCuencaException e){
            throw new RuntimeException(e);
        }
    }

}

