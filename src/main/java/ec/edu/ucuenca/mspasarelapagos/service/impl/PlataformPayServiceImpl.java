package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PlataformPayMapper;
import ec.edu.ucuenca.mspasarelapagos.model.domain.PlataformPay;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PlataformPayRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PlataformPayService;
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
public class PlataformPayServiceImpl implements PlataformPayService {

    private final PlataformPayRepository plataformPayRepository;
    private final PlataformPayMapper plataformPayMapper;
    private static final Logger log= LoggerFactory.getLogger(PlataformPayServiceImpl.class);

    @Override
    public PlataformPay createPlataformPay(PlataformPay plataformPay) {
        try {
            PlataformPayEntity plataformPayEntity = plataformPayMapper.toEntity(plataformPay);
            DatosSession datosSession=new DatosSession();
            plataformPayEntity.setFechaCreacion(new Date());
            plataformPayEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            plataformPayEntity.setEstaActivo("S");
            PlataformPay plataformPayNew=plataformPayMapper.entityTo(plataformPayRepository.save(plataformPayEntity));
            log.info("SUCCESS CREATE PLATAFORM PAY WITH ID: "+plataformPayNew.getIdPlataformPay());
            return plataformPayNew;
        }catch (UCuencaException e){
            throw new RuntimeException(e);
        }
    }
}
