package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.Date;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateVirtualKeyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.ProductVirtualKeyTypeEnum;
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

        virtualKey = ProductVirtualKeyEntity.builder().includeOriginEmail(createDTO.getIncludeOriginEmail())
                .keyType(type).origin(origin)
                .keyBody(createDTO.getKeyBody()).build();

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
    public ProductVirtualKeyEntity deleteVirtualKey(Long originId, Map<String, Object> key_body) {
        // TODO Auto-generated method stub
        throw new PasarelaPagosException("Not implemented yet", HttpStatus.INTERNAL_SERVER_ERROR);

        // return null;
    }

    @Override
    public ProductVirtualKeyEntity getVirtualKey(Long originId, Map<String, Object> keyBody) {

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
    public ProductVirtualKeyEntity getVirtualKey(Map<String, Object> keyBody) {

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
    public ProductVirtualKeyEntity getOrCreateVirtualKey(Long originId, Map<String, Object> keyBody) {

        String jsonKeyBody = "";
        try {
            jsonKeyBody = new ObjectMapper().writeValueAsString(keyBody);
        } catch (JsonProcessingException e) {
            throw new PasarelaPagosException("Malformed Key body", HttpStatus.BAD_REQUEST);
        }

        ProductVirtualKeyEntity virtualKeyEntity = virtualKeyRepository.findByFootPrint(originId, jsonKeyBody);

        if (virtualKeyEntity == null) {

            // I may regret this but im in a hurry, lets keep just the "NOVA_COURSE" hard
            // coded for now
            CreateVirtualKeyDTO createDTO = CreateVirtualKeyDTO.builder().keyBody(keyBody)
                    .originId(originId).keyType(ProductVirtualKeyTypeEnum.NOVA_COURSE.toString()).build();

            virtualKeyEntity = this.createVirtualKey(createDTO);
        }

        return virtualKeyEntity;
    }

}
