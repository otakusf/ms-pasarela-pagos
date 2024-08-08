package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.OriginMapper;
import ec.edu.ucuenca.mspasarelapagos.model.domain.Origin;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.service.OriginService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jvnet.hk2.annotations.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
@Slf4j
public class OriginServiceImpl implements OriginService{

    private final OriginRepository originRepository;
    private final OriginMapper originMapper;
    private static final Logger log= LoggerFactory.getLogger(OriginServiceImpl.class);

    @Override
    public Origin createOrigin(Origin origin) {
        OriginEntity originEntity = originMapper.toEntity(origin);
        //log.info("SUCCESS CREATE ORIGIN "+origin.getName());
        return originMapper.entityTo(originRepository.save(originEntity));
    }
}
