package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.ProductVirtualKeyMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateVirtualKeyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateVirtualKeyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.ProductVirtualKeyTypeEnum;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.ProductVirtualKeyRepository;
import ec.edu.ucuenca.mspasarelapagos.service.ProductVirtualKeyService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Class service to Type coupon
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductVirtualKeyServiceImpl implements ProductVirtualKeyService {

    private final OriginRepository originRepository;
    private final ProductVirtualKeyRepository virtualKeyRepository;
    private final ProductVirtualKeyMapper virtualKeyMapper;

    @Override
    public ProductVirtualKeyEntity createVirtualKey(CreateVirtualKeyDTO createDTO) {
        ProductVirtualKeyTypeEnum type;
        try {
            type = ProductVirtualKeyTypeEnum.valueOf(createDTO.getKeyType());
        } catch (IllegalArgumentException ex) {
            log.error("ERROR: Type not supported");
            throw new PasarelaPagosException("ERROR: Key type not supported", HttpStatus.BAD_REQUEST);
        }

        OriginEntity origin = originRepository.findByIdOrigin(createDTO.getOriginId());

        if (origin == null) {
            log.error("ERROR: Origin not found");
            throw new PasarelaPagosException("ERROR: Origin not found", HttpStatus.CONFLICT);
        }

        if (createDTO.getKeyBody().getConfigType().equals(type)) {
            log.error("ERROR: keytype from body and request are different");
            throw new PasarelaPagosException("ERROR: keytype from body and request are different", HttpStatus.CONFLICT);
        }

        String jsonKeyBody = "";
        try {
            jsonKeyBody = new ObjectMapper().writeValueAsString(createDTO.getKeyBody());
        } catch (JsonProcessingException e) {
            throw new PasarelaPagosException("Malformed Key body", HttpStatus.BAD_REQUEST);
        }

        ProductVirtualKeyEntity virtualKey = virtualKeyRepository.findByFootPrint(createDTO.getOriginId(),
                jsonKeyBody);

        if (virtualKey != null) {
            log.error("ERROR: Duplicate virtual key");
            throw new PasarelaPagosException("ERROR: Duplicate virtual key", HttpStatus.CONFLICT);
        }

        virtualKey = virtualKeyMapper.toEntity(createDTO);
        virtualKey.setOrigin(origin);
        virtualKey.setAllowBrokenEnrollment(false);

        // virtualKey =
        // ProductVirtualKeyEntity.builder().includeOriginEmail(createDTO.getIncludeOriginEmail())
        // .keyType(type).origin(origin)
        // .keyBody(createDTO.getKeyBody()).build();

        DatosSession session = new DatosSession();
        virtualKey.setEstaActivo("S");
        virtualKey.setFechaCreacion(new Date());

        try {
            virtualKey.setUsuarioCreacion(session.recuperaUsuario());
        } catch (UCuencaException e) {
            virtualKey.setUsuarioCreacion("usuarioSinAuditoria");
        }

        virtualKey = virtualKeyRepository.save(virtualKey);

        return virtualKey;
    }

    @Override
    public ProductVirtualKeyEntity deleteVirtualKey(Long originId, ProductVirtualKeyBody key_body) {
        // TODO Auto-generated method stub
        throw new PasarelaPagosException("Not implemented yet", HttpStatus.INTERNAL_SERVER_ERROR);

        // return null;
    }

    @Override
    public ProductVirtualKeyEntity getVirtualKey(Long originId, ProductVirtualKeyBody keyBody) {

        String jsonKeyBody = "";
        try {
            jsonKeyBody = new ObjectMapper().writeValueAsString(keyBody);
        } catch (JsonProcessingException e) {
            throw new PasarelaPagosException("Malformed Key body", HttpStatus.BAD_REQUEST);
        }

        log.info("SEARCHING KEY: " + jsonKeyBody + " in origin " + originId);
        return virtualKeyRepository.findByFootPrint(originId, jsonKeyBody);
    }

    @Override
    public ProductVirtualKeyEntity getVirtualKey(ProductVirtualKeyBody keyBody) {

        String jsonKeyBody = "";
        try {
            jsonKeyBody = new ObjectMapper().writeValueAsString(keyBody);
        } catch (JsonProcessingException e) {
            throw new PasarelaPagosException("Malformed Key body", HttpStatus.BAD_REQUEST);
        }

        log.info("SEARCHING KEY: " + jsonKeyBody);
        return virtualKeyRepository.findByFootPrint(jsonKeyBody);
    }

    @Override
    public ProductVirtualKeyEntity getOrCreateVirtualKey(Long originId, ProductVirtualKeyBody keyBody) {

        String jsonKeyBody = "";
        try {
            jsonKeyBody = new ObjectMapper().writeValueAsString(keyBody);
        } catch (JsonProcessingException e) {
            throw new PasarelaPagosException("Malformed Key body", HttpStatus.BAD_REQUEST);
        }

        ProductVirtualKeyEntity virtualKeyEntity = virtualKeyRepository.findByFootPrint(originId, jsonKeyBody);

        if (virtualKeyEntity == null) {

            // This is a bit redundant but I just want to avoid writing another function
            // that the only step it skips is the mapper
            CreateVirtualKeyDTO createDTO = CreateVirtualKeyDTO.builder()
                    .keyBody(virtualKeyMapper.toKeyBodyDTO(keyBody))
                    .originId(originId).keyType(keyBody.getConfigType().toString()).build();

            virtualKeyEntity = this.createVirtualKey(createDTO);
        }

        return virtualKeyEntity;
    }

    @Override
    public ProductVirtualKeyEntity updateVirtualKey(UpdateVirtualKeyDTO updateDTO) {

        OriginEntity origin = originRepository.findByIdOrigin(updateDTO.getOriginId());

        if (origin == null) {
            log.error("ERROR: Origin not found");
            throw new PasarelaPagosException("ERROR: Origin not found", HttpStatus.CONFLICT);
        }

        String jsonKeyBody = "";
        try {
            jsonKeyBody = new ObjectMapper().writeValueAsString(updateDTO.getKeyBody());
        } catch (JsonProcessingException e) {
            throw new PasarelaPagosException("Malformed Key body", HttpStatus.BAD_REQUEST);
        }

        ProductVirtualKeyEntity virtualKey = virtualKeyRepository.findByFootPrint(updateDTO.getOriginId(),
                jsonKeyBody);

        if (virtualKey == null) {
            log.error("ERROR: virtual key not found");
            throw new PasarelaPagosException("ERROR: virtual key not found", HttpStatus.CONFLICT);
        }

        DatosSession session = new DatosSession();

        if (updateDTO.getAllowBrokenEnrollment() != null)
            virtualKey.setAllowBrokenEnrollment(updateDTO.getAllowBrokenEnrollment());
        if (updateDTO.getIncludeOriginEmail() != null)
            virtualKey.setIncludeOriginEmail(updateDTO.getIncludeOriginEmail());

        virtualKey.setFechaActualizacion(new Date());

        try {
            virtualKey.setUsuarioActualizacion(session.recuperaUsuario());
        } catch (UCuencaException e) {
            virtualKey.setUsuarioCreacion("usuarioSinAuditoria");
        }

        virtualKey = virtualKeyRepository.save(virtualKey);

        return virtualKey;
    }

    @Override
    public List<ProductVirtualKeyEntity> updateAllVirtualKey(List<UpdateVirtualKeyDTO> updateDTOList) {

        List<Long> uniqueOriginId = updateDTOList.stream().map((dto) -> dto.getOriginId()).distinct().toList();

        List<OriginEntity> origin = originRepository.findAllByIdOrigin(uniqueOriginId);

        if (origin.size() != uniqueOriginId.size()) {
            log.error("ERROR: One or more origins not found");
            throw new PasarelaPagosException("ERROR: One or more origins not found", HttpStatus.CONFLICT);
        }

        // This wont be the most performant operation, hopefully this wont be a problem
        DatosSession session = new DatosSession();
        List<ProductVirtualKeyEntity> virtualKeyList = new ArrayList<>();
        for (UpdateVirtualKeyDTO updateDTO : updateDTOList) {
            String jsonKeyBody = "";
            try {
                jsonKeyBody = new ObjectMapper().writeValueAsString(updateDTO.getKeyBody());
            } catch (JsonProcessingException e) {
                throw new PasarelaPagosException("Malformed Key body", HttpStatus.BAD_REQUEST);
            }

            ProductVirtualKeyEntity virtualKey = virtualKeyRepository.findByFootPrint(updateDTO.getOriginId(),
                    jsonKeyBody);

            if (virtualKey == null) {
                log.error("ERROR: a virtual key could not be found");
                throw new PasarelaPagosException("ERROR: a virtual key could not be found", HttpStatus.CONFLICT);
            }

            if (updateDTO.getAllowBrokenEnrollment() != null)
                virtualKey.setAllowBrokenEnrollment(updateDTO.getAllowBrokenEnrollment());
            if (updateDTO.getIncludeOriginEmail() != null)
                virtualKey.setIncludeOriginEmail(updateDTO.getIncludeOriginEmail());
            virtualKey.setFechaActualizacion(new Date());

            try {
                virtualKey.setUsuarioActualizacion(session.recuperaUsuario());
            } catch (UCuencaException e) {
                virtualKey.setUsuarioCreacion("usuarioSinAuditoria");
            }

            virtualKeyList.add(virtualKey);
        }

        return virtualKeyRepository.saveAll(virtualKeyList);
    }

}
