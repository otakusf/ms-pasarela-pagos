package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PlataformPayMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PlataformPayDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PlataformPayRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PlataformPayService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
/**
 * Class service implement for plataform pay
 * @author mayra.llanos
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PlataformPayServiceImpl implements PlataformPayService {

    private final PlataformPayRepository plataformPayRepository;
    private final PlataformPayMapper plataformPayMapper;

    /**
     * Method for create new plataform pay
     * @param plataformPay
     * @return
     */
    @Override
    public PlataformPayDto createPlataformPay(PlataformPayDto plataformPay) {
        try {
            PlataformPayEntity plataformPayEntity = plataformPayMapper.toEntity(plataformPay);
            DatosSession datosSession=new DatosSession();
            plataformPayEntity.setFechaCreacion(new Date());
            try {
                plataformPayEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            plataformPayEntity.setEstaActivo("S");
            PlataformPayDto plataformPayNew=plataformPayMapper.entityTo(plataformPayRepository.save(plataformPayEntity));
            log.info("SUCCESS CREATE PLATAFORM PAY WITH ID: "+plataformPayNew.getIdPlataformPay());
            return plataformPayNew;
        }catch (MapperException e){
            log.error("ERROR MAPPING ENTITY FOR PLATAFORM PAY: "+plataformPay.getName());
            throw new MapperException("ERROR MAPPING ENTITY FOR PLATAFORM PAY: " + plataformPay.getName(), e);
        }
    }
}
