package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.OriginMapper;
import ec.edu.ucuenca.mspasarelapagos.model.domain.Origin;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.service.OriginService;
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
public class OriginServiceImpl implements OriginService{

    private final OriginRepository originRepository;
    private final OriginMapper originMapper;
    private static final Logger log= LoggerFactory.getLogger(OriginServiceImpl.class);

    @Override
    public Origin createOrigin(Origin origin) {
        try {
            OriginEntity originEntity = originMapper.toEntity(origin);
            DatosSession datosSession=new DatosSession();
            originEntity.setFechaCreacion(new Date());
            originEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            originEntity.setEstaActivo("S");
            Origin originNew= originMapper.entityTo(originRepository.save(originEntity));
            log.info("SUCCESS CREATE ORIGIN "+origin.getName());
            return originNew;
        } catch (UCuencaException e) {
            throw new RuntimeException(e);
        }
    }
}
