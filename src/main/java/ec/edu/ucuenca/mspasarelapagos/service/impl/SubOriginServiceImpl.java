// package ec.edu.ucuenca.mspasarelapagos.service.impl;
//
// import org.springframework.http.HttpStatus;
// import org.springframework.stereotype.Service;
//
// import
// ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
// import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateSubOriginDTO;
// import ec.edu.ucuenca.mspasarelapagos.model.dto.OriginDto;
// import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
// import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEntity;
// import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
// import
// ec.edu.ucuenca.mspasarelapagos.repository.SubOriginEmailConfigRepository;
// import ec.edu.ucuenca.mspasarelapagos.repository.SubOriginEmailRepository;
// import ec.edu.ucuenca.mspasarelapagos.repository.SubOriginRepository;
// import ec.edu.ucuenca.mspasarelapagos.service.OriginService;
// import ec.edu.ucuenca.mspasarelapagos.service.SubOriginService;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
//
// /**
// * Class service to Origin
// *
// * @author mayra.llanos
// * @version 1.0
// */
// @RequiredArgsConstructor
// @Slf4j
// @Service
// public class SubOriginServiceImpl implements SubOriginService {
//
// private final OriginRepository originRepository;
// private final SubOriginRepository subOriginRepository;
// private final SubOriginEmailRepository subOriginEmailRepository;
// private final SubOriginEmailConfigRepository subOriginEmailConfigRepository;
//
// @Override
// public OriginDto createSubOrigin(Long originId, CreateSubOriginDTO
// subOriginDTO) {
//
// OriginEntity originEntity = originRepository.findByIdOrigin(originId);
//
// if (originEntity == null) {
// throw new PasarelaPagosException("ERROR: ORIGIN NOT FOUND",
// HttpStatus.BAD_REQUEST);
// }
//
// SubOriginEntity subOriginEntity =
// SubOriginEntity.builder().origin(originEntity).name(subOriginDTO.getName())
// .build();
//
// subOriginEntity = subOriginRepository.save(subOriginEntity);
//
// return null;
// }
//
// }
