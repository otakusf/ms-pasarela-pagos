package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.OriginMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.OriginDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.service.OriginService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
/**
 * Class service implement for origin
 * @author mayra.llanos
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OriginServiceImpl implements OriginService{

    private final OriginRepository originRepository;
    private final OriginMapper originMapper;

    /**
     * Method that create origin
     * @param origin
     * @return
     */
    @Override
    public OriginDto createOrigin(OriginDto origin) {
        try {
            OriginEntity originEntity = originMapper.toEntity(origin);
            DatosSession datosSession=new DatosSession();
            originEntity.setFechaCreacion(new Date());
            try {
                originEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            } catch (Exception e) {
                log.error(e.getMessage());
                throw new RuntimeException(e);
            }
            originEntity.setEstaActivo("S");
            OriginDto originNew= originMapper.entityTo(originRepository.save(originEntity));
            log.info("SUCCESS CREATE ORIGIN WITH ID: "+originNew.getIdOrigin());
            return originNew;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR ORIGIN: "+origin.getName());
            throw new MapperException("ERROR MAPPING ENTITY FOR ORIGIN: " + origin.getName(), e);
        }
    }

}
