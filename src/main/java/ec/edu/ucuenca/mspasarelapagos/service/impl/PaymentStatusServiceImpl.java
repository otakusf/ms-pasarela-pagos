package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentStatusMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentStatusDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentStatusEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentStatusRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentStatusService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaymentStatusServiceImpl implements PaymentStatusService {

    private final PaymentStatusRepository paymentStatusRepository;
    private final PaymentStatusMapper paymentStatusMapper;

    @Override
    public PaymentStatusDto createPaymentStatus(PaymentStatusDto paymentStatus) {
        try {
            PaymentStatusEntity paymentStatusEntity=paymentStatusMapper.toEntity(paymentStatus);
            DatosSession datosSession=new DatosSession();
            paymentStatusEntity.setFechaCreacion(new Date());
            try {
                paymentStatusEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            paymentStatusEntity.setEstaActivo("S");
            PaymentStatusDto paymentStatusNew=paymentStatusMapper.entityTo(paymentStatusRepository.save(paymentStatusEntity));
            log.info("SUCCESS CREATE PAYMENT STATUS WITH ID: "+paymentStatusNew.getIdPaymentStatus());
            return paymentStatusNew;
        }catch (MapperException e){
            log.error("ERROR MAPPING ENTITY FOR PAYMENT STATUS: "+paymentStatus.getStatusName());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT STATUS: " + paymentStatus.getStatusName(), e);
        }
    }

}

