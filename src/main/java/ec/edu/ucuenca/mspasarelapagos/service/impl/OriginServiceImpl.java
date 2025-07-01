package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.OriginMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.OriginDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateOriginDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.service.OriginService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Class service implement for origin
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OriginServiceImpl implements OriginService {

    private final OriginRepository originRepository;
    private final OriginMapper originMapper;

    /**
     * Method that create origin
     * 
     * @param origin
     * @return
     */
    @Override
    public OriginDto createOrigin(OriginDto origin) {
        try {
            OriginEntity originEntity = originMapper.toEntity(origin);
            DatosSession datosSession = new DatosSession();
            originEntity.setFechaCreacion(new Date());
            try {
                originEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            } catch (Exception e) {
                log.error(e.getMessage());
                throw new RuntimeException(e);
            }
            originEntity.setEstaActivo("S");
            OriginDto originNew = originMapper.entityTo(originRepository.save(originEntity));
            log.info("SUCCESS CREATE ORIGIN WITH ID: " + originNew.getIdOrigin());
            return originNew;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR ORIGIN: " + origin.getName());
            throw new MapperException("ERROR MAPPING ENTITY FOR ORIGIN: " + origin.getName(), e);
        }
    }

    @Override
    public OriginDto updateOrigin(Long originId, UpdateOriginDto originUpdateDto) {

        OriginEntity origin = originRepository.findByIdOrigin(originId);

        if (origin == null) {
            log.error("ERROR: ORIGIN WITH ID " + originId + " NOT FOUND");
            throw new PasarelaPagosException("ERROR: ORIGIN NOT FOUND", HttpStatus.BAD_REQUEST);
        }

        origin.setName(originUpdateDto.getName());
        origin.setEmail(originUpdateDto.getEmail());
        origin.setPersonInCharge(originUpdateDto.getPersonInCharge());
        origin.setFechaActualizacion(new Date());

        DatosSession datosSession = new DatosSession();

        try {
            origin.setUsuarioActualizacion(datosSession.recuperaUsuario());
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }

        origin = originRepository.save(origin);

        return originMapper.entityTo(origin);

    }

    @Override
    public OriginDto getOrigin(Long originId) {
        OriginEntity origin = originRepository.findByIdOrigin(originId);

        if (origin == null) {
            log.error("ERROR: ORIGIN WITH ID " + originId + " NOT FOUND");
            throw new PasarelaPagosException("ERROR: ORIGIN NOT FOUND", HttpStatus.NOT_FOUND);
        }

        return originMapper.entityTo(origin);
    }

    @Override
    public OriginDto getOriginByUnitId(Long unitId) {
        OriginEntity origin = originRepository.findByUnitId(unitId);

        if (origin == null) {
            log.error("ERROR: ORIGIN WITH ID " + unitId + " NOT FOUND");
            throw new PasarelaPagosException("ERROR: ORIGIN NOT FOUND", HttpStatus.NOT_FOUND);
        }

        return originMapper.entityTo(origin);
    }

}
