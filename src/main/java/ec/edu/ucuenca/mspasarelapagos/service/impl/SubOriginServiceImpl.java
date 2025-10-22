package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.ProductVirtualKeyMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.SubOriginMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateEmailConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateSubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateVirtualKeyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginEmailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateSubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateSubOriginEmailConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateSubOriginEmailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailConfigEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.ProductVirtualKeyRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.SubOriginEmailConfigRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.SubOriginEmailRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.SubOriginRepository;
import ec.edu.ucuenca.mspasarelapagos.service.ProductVirtualKeyService;
import ec.edu.ucuenca.mspasarelapagos.service.SubOriginService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.transaction.Transactional;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginEmailConfigDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Class service to Origin
 *
 * @author mayra.llanos
 * @version 1.0
 */
@RequiredArgsConstructor
@Slf4j
@Service
public class SubOriginServiceImpl implements SubOriginService {

    private final OriginRepository originRepository;
    private final SubOriginRepository subOriginRepository;
    private final SubOriginEmailRepository subOriginEmailRepository;
    private final SubOriginEmailConfigRepository subOriginEmailConfigRepository;
    private final ProductVirtualKeyService productVirtualKeyService;
    private final ProductVirtualKeyRepository productVirtualKeyRepository;
    private final ProductVirtualKeyMapper virtualKeyMapper;

    private final SubOriginMapper subOriginMapper;

    @Override
    public SubOriginDTO createSubOrigin(Long originId, CreateSubOriginDTO subOriginDTO) {

        OriginEntity originEntity = originRepository.findByIdOrigin(originId);

        if (originEntity == null) {
            throw new PasarelaPagosException("ERROR: ORIGIN NOT FOUND",
                    HttpStatus.BAD_REQUEST);
        }

        SubOriginEntity subOriginEntity = SubOriginEntity.builder().origin(originEntity).name(subOriginDTO.getName())
                .build();

        subOriginEntity.setEstaActivo("S");
        subOriginEntity.setFechaCreacion(new Date());

        try {
            DatosSession session = new DatosSession();
            subOriginEntity.setUsuarioCreacion(session.recuperaUsuario());
        } catch (UCuencaException e) {
            subOriginEntity.setUsuarioCreacion("usuarioSinAuditoria");
        }

        subOriginEntity = subOriginRepository.save(subOriginEntity);

        return subOriginMapper.entityTo(subOriginEntity);
    }

    @Override
    public List<SubOriginDTO> getSubOrigins(Long originId) {

        OriginEntity originEntity = originRepository.findByIdOrigin(originId);

        if (originEntity == null) {
            throw new PasarelaPagosException("ERROR: ORIGIN NOT FOUND",
                    HttpStatus.BAD_REQUEST);
        }

        List<SubOriginEntity> subOrigins = subOriginRepository.findByOriginId(originId);

        return subOriginMapper.entityListTo(subOrigins);
    }

    @Override
    public SubOriginEmailDTO addEmail(Long originId, Long subOriginId, SubOriginEmailDTO email) {

        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.BAD_REQUEST);

        SubOriginEmailEntity newEmail = subOriginMapper.toEmailEntity(email);

        // We dont want to accidentally update a record
        newEmail.setIdSubOriginEmail(null);
        newEmail.setEstaActivo("S");
        newEmail.setFechaCreacion(new Date());
        newEmail.setSubOrigin(subOriginEntity);

        try {
            DatosSession session = new DatosSession();
            newEmail.setUsuarioCreacion(session.recuperaUsuario());
        } catch (UCuencaException e) {
            newEmail.setUsuarioCreacion("usuarioSinAuditoria");
        }

        newEmail = subOriginEmailRepository.save(newEmail);

        return subOriginMapper.emailEntityTo(newEmail);
    }

    @Override
    @Transactional
    public List<SubOriginEmailDTO> addEmailList(Long originId, Long subOriginId, List<SubOriginEmailDTO> emailList) {

        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.BAD_REQUEST);

        List<SubOriginEmailEntity> emailEntityList = subOriginMapper.listToEmailEntity(emailList);

        for (var newEmail : emailEntityList) {
            newEmail.setIdSubOriginEmail(null);
            newEmail.setEstaActivo("S");
            newEmail.setFechaCreacion(new Date());
            newEmail.setSubOrigin(subOriginEntity);

            try {
                DatosSession session = new DatosSession();
                newEmail.setUsuarioCreacion(session.recuperaUsuario());
            } catch (UCuencaException e) {
                newEmail.setUsuarioCreacion("usuarioSinAuditoria");
            }
        }

        try {
            emailEntityList = subOriginEmailRepository.saveAll(emailEntityList);

        } catch (DataIntegrityViolationException e) {
            throw new PasarelaPagosException("Error inserting records in batch: " + e.getMessage(),
                    HttpStatus.CONFLICT);
        } catch (Exception e) {
            throw new PasarelaPagosException("Error inserting records in batch: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return subOriginMapper.emailEntityListTo(emailEntityList);
    }

    @Override
    public List<SubOriginEmailDTO> getSubOriginEmails(Long originId, Long subOriginId) {
        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        // This valiation might be a bit strange but I prefer to gracefully fail rather
        // than sending an empty array when a suborigin doesn't actually exists
        // Also, by using both origin and sub origin id we implicitly check origin
        // existence since the creation of the subOrigin validates origin
        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.BAD_REQUEST);

        // Yes, we could return the email list from the subOriginEntity but that would
        // require to filter out the non active emails, so I rather put that burden on
        // the database
        List<SubOriginEmailEntity> emails = subOriginEmailRepository.findBySubOriginId(subOriginId);

        return subOriginMapper.emailEntityListTo(emails);
    }

    @Override
    public SubOriginEmailConfigDTO addEmailConfig(Long originId, Long subOriginId,
            CreateEmailConfigDTO emailConfigDTO) {

        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.BAD_REQUEST);

        // if (!emailConfigDTO.getKeyBody().containsKey("configType"))
        // throw new PasarelaPagosException("ERROR: CONFIG TYPE NOT PRESENT IN KEY
        // BODY",
        // HttpStatus.BAD_REQUEST);
        ProductVirtualKeyBody keyBody = virtualKeyMapper.toKeyBody(emailConfigDTO.getKeyBody());

        ProductVirtualKeyEntity virtualKey = productVirtualKeyService.getOrCreateVirtualKey(originId,
                keyBody);

        // if (virtualKey == null) {
        // String configType = emailConfigDTO.getKeyBody().get("configType").toString();
        // CreateVirtualKeyDTO createVirtual = CreateVirtualKeyDTO.builder()
        // .originId(originId)
        // .keyBody(emailConfigDTO.getKeyBody()).keyType(configType)
        // .includeOriginEmail(emailConfigDTO.getIncludeOriginEmail())
        // .build();
        // virtualKey = productVirtualKeyService.createVirtualKey(createVirtual);
        // }

        SubOriginEmailConfigEntity emailConfigEntity = SubOriginEmailConfigEntity.builder()
                .product(virtualKey)
                .subOrigin(subOriginEntity)
                .build();

        emailConfigEntity.setEstaActivo("S");
        emailConfigEntity.setFechaCreacion(new Date());

        try {
            DatosSession session = new DatosSession();
            emailConfigEntity.setUsuarioCreacion(session.recuperaUsuario());
        } catch (UCuencaException e) {
            emailConfigEntity.setUsuarioCreacion("usuarioSinAuditoria");
        }

        emailConfigEntity = subOriginEmailConfigRepository.save(emailConfigEntity);

        return subOriginMapper.emailConfigEntityTo(emailConfigEntity);
    }

    @Override
    public List<SubOriginEmailConfigDTO> addEmailConfigList(Long originId, Long subOriginId,
            List<CreateEmailConfigDTO> emailConfigDTOList) {
        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.BAD_REQUEST);

        List<SubOriginEmailConfigEntity> configEntityList = new ArrayList<>();

        for (var emailConfigDTO : emailConfigDTOList) {

            // First check for corrupted key
            // if (!emailConfigDTO.getKeyBody().containsKey("configType"))
            // throw new PasarelaPagosException("ERROR: CONFIG TYPE NOT PRESENT IN KEY
            // BODY",
            // HttpStatus.BAD_REQUEST);

            // Always check if there is already a key we can use
            // ProductVirtualKeyEntity virtualKey =
            // productVirtualKeyService.getVirtualKey(originId,
            // emailConfigDTO.getKeyBody());

            // If not, we have to create one, for each product
            // if (virtualKey == null) {
            // String configType = emailConfigDTO.getKeyBody().get("configType").toString();
            // CreateVirtualKeyDTO createVirtual = CreateVirtualKeyDTO.builder()
            // .originId(originId)
            // .keyBody(emailConfigDTO.getKeyBody()).keyType(configType)
            // .includeOriginEmail(emailConfigDTO.getIncludeOriginEmail())
            // .build();
            // virtualKey = productVirtualKeyService.createVirtualKey(createVirtual);
            // }

            ProductVirtualKeyBody keyBody = virtualKeyMapper.toKeyBody(emailConfigDTO.getKeyBody());

            ProductVirtualKeyEntity virtualKey = productVirtualKeyService.getOrCreateVirtualKey(originId,
                    keyBody);

            SubOriginEmailConfigEntity emailConfigEntity = SubOriginEmailConfigEntity.builder()
                    .product(virtualKey)
                    .subOrigin(subOriginEntity)
                    .build();

            emailConfigEntity.setEstaActivo("S");
            emailConfigEntity.setFechaCreacion(new Date());

            try {
                DatosSession session = new DatosSession();
                emailConfigEntity.setUsuarioCreacion(session.recuperaUsuario());
            } catch (UCuencaException e) {
                emailConfigEntity.setUsuarioCreacion("usuarioSinAuditoria");
            }

            configEntityList.add(emailConfigEntity);
        }

        try {

            configEntityList = subOriginEmailConfigRepository.saveAll(configEntityList);

        } catch (DataIntegrityViolationException e) {
            throw new PasarelaPagosException("Error inserting records in batch: " + e.getMessage(),
                    HttpStatus.CONFLICT);
        } catch (Exception e) {
            throw new PasarelaPagosException("Error inserting records in batch: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return subOriginMapper.emailConfigEntityListTo(configEntityList);
    }

    @Override
    public List<SubOriginEmailConfigDTO> getSubOriginEmailConfigs(Long originId, Long subOriginId) {

        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.BAD_REQUEST);

        // Yes, we could return the email list from the subOriginEntity but that would
        // require to filter out the non active emails, so I rather put that burden on
        // the database
        List<SubOriginEmailConfigEntity> emailConfigs = subOriginEmailConfigRepository.findBySubOriginId(subOriginId);

        return subOriginMapper.emailConfigEntityListTo(emailConfigs);
    }

    @Override
    public SubOriginDTO deleteSubOrigin(Long originId, Long subOriginId) {

        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.NOT_FOUND);

        DatosSession session = new DatosSession();

        for (var email : subOriginEntity.getEmails()) {

            email.setEstaActivo("N");
            email.setFechaActualizacion(new Date());

            try {
                email.setUsuarioActualizacion(session.recuperaUsuario());
            } catch (UCuencaException e) {
                email.setUsuarioActualizacion("usuarioSinAuditoria");
            }

            email = subOriginEmailRepository.save(email);
        }

        for (var emailConfig : subOriginEntity.getSubOriginConfigs()) {

            emailConfig.setEstaActivo("N");
            emailConfig.setFechaActualizacion(new Date());

            try {
                emailConfig.setUsuarioActualizacion(session.recuperaUsuario());
            } catch (UCuencaException e) {
                emailConfig.setUsuarioActualizacion("usuarioSinAuditoria");
            }

            emailConfig = subOriginEmailConfigRepository.save(emailConfig);
        }

        subOriginEntity.setEstaActivo("N");
        subOriginEntity.setFechaActualizacion(new Date());

        try {
            subOriginEntity.setUsuarioActualizacion(session.recuperaUsuario());
        } catch (UCuencaException e) {
            subOriginEntity.setUsuarioActualizacion("usuarioSinAuditoria");
        }

        subOriginEntity = subOriginRepository.save(subOriginEntity);

        return subOriginMapper.entityTo(subOriginEntity);
    }

    @Override
    public SubOriginEmailDTO deleteEmail(Long originId, Long subOriginId, Long emailId) {

        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.NOT_FOUND);

        SubOriginEmailEntity emailEntity = subOriginEmailRepository.findBySubOriginIdAndEmailId(subOriginId, emailId);

        if (emailEntity == null)
            throw new PasarelaPagosException("ERROR: EMAIL NOT FOUND",
                    HttpStatus.NOT_FOUND);

        DatosSession session = new DatosSession();
        emailEntity.setEstaActivo("N");
        emailEntity.setFechaActualizacion(new Date());

        try {
            emailEntity.setUsuarioActualizacion(session.recuperaUsuario());
        } catch (UCuencaException e) {
            emailEntity.setUsuarioActualizacion("usuarioSinAuditoria");
        }

        emailEntity = subOriginEmailRepository.save(emailEntity);

        return subOriginMapper.emailEntityTo(emailEntity);
    }

    @Override
    public SubOriginEmailConfigDTO deleteEmailConfig(Long originId, Long subOriginId, Long configId) {

        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.NOT_FOUND);

        SubOriginEmailConfigEntity configEntity = subOriginEmailConfigRepository
                .findBySubOriginIdAndConfigId(subOriginId, configId);

        if (configEntity == null)
            throw new PasarelaPagosException("ERROR: EMAIL CONFIG NOT FOUND",
                    HttpStatus.NOT_FOUND);

        DatosSession session = new DatosSession();
        configEntity.setEstaActivo("N");
        configEntity.setFechaActualizacion(new Date());

        try {
            configEntity.setUsuarioActualizacion(session.recuperaUsuario());
        } catch (UCuencaException e) {
            configEntity.setUsuarioActualizacion("usuarioSinAuditoria");
        }

        configEntity = subOriginEmailConfigRepository.save(configEntity);

        return subOriginMapper.emailConfigEntityTo(configEntity);
    }

    @Override
    public SubOriginDTO updateSubOrigin(Long originId, Long subOriginId, UpdateSubOriginDTO updateDTO) {
        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.NOT_FOUND);

        DatosSession session = new DatosSession();

        subOriginEntity.setFechaActualizacion(new Date());

        try {
            subOriginEntity.setUsuarioActualizacion(session.recuperaUsuario());
        } catch (UCuencaException e) {
            subOriginEntity.setUsuarioActualizacion("usuarioSinAuditoria");
        }

        // yep.... all that mambo so we can... update the name.... geez
        subOriginEntity.setName(updateDTO.getName());

        subOriginEntity = subOriginRepository.save(subOriginEntity);

        return subOriginMapper.entityTo(subOriginEntity);
    }

    @Override
    public SubOriginEmailDTO updateEmail(Long originId, Long subOriginId, Long emailId,
            UpdateSubOriginEmailDTO updateDTO) {

        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.BAD_REQUEST);

        SubOriginEmailEntity emailEntity = subOriginEmailRepository.findBySubOriginIdAndEmailId(subOriginId, emailId);

        if (emailEntity == null)
            throw new PasarelaPagosException("ERROR: EMAIL NOT FOUND",
                    HttpStatus.NOT_FOUND);

        DatosSession session = new DatosSession();

        emailEntity.setFechaActualizacion(new Date());

        try {
            emailEntity.setUsuarioActualizacion(session.recuperaUsuario());
        } catch (UCuencaException e) {
            emailEntity.setUsuarioActualizacion("usuarioSinAuditoria");
        }

        emailEntity.setEmail(updateDTO.getEmail());
        emailEntity.setRecipientName(updateDTO.getRecipientName());

        emailEntity = subOriginEmailRepository.save(emailEntity);

        return subOriginMapper.emailEntityTo(emailEntity);
    }

    @Override
    public SubOriginEmailConfigDTO updateEmailConfig(Long originId, Long subOriginId, Long configId,
            UpdateSubOriginEmailConfigDTO updateDTO) {

        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.BAD_REQUEST);

        SubOriginEmailConfigEntity emailConfigEntity = subOriginEmailConfigRepository
                .findBySubOriginIdAndConfigId(subOriginId, configId);

        if (emailConfigEntity == null)
            throw new PasarelaPagosException("ERROR: EMAIL CONFIG NOT FOUND",
                    HttpStatus.NOT_FOUND);

        // In theory we can blindly trust that the key exists since it sohuld be created
        // at the same time
        ProductVirtualKeyEntity keyEntity = emailConfigEntity.getProduct();

        DatosSession session = new DatosSession();

        keyEntity.setFechaActualizacion(new Date());

        try {
            keyEntity.setUsuarioActualizacion(session.recuperaUsuario());
        } catch (UCuencaException e) {
            keyEntity.setUsuarioActualizacion("usuarioSinAuditoria");
        }

        keyEntity.setIncludeOriginEmail(updateDTO.getIncludeOriginEmail());
        keyEntity = productVirtualKeyRepository.save(keyEntity);

        // In theory at this point there is no need for null checking since we already
        // found a config entity previously
        SubOriginEmailConfigEntity configEntity = subOriginEmailConfigRepository.findById(configId).orElse(null);

        return subOriginMapper.emailConfigEntityTo(configEntity);
    }

    @Override
    @Transactional
    public List<SubOriginEmailDTO> updateEmailList(Long originId, Long subOriginId,
            List<SubOriginEmailDTO> updateDTOList) {
        long notValidIdCount = updateDTOList.stream()
                .map(SubOriginEmailDTO::getIdSubOriginEmail)
                .filter(Objects::isNull)
                .count();

        if (notValidIdCount > 0)
            throw new PasarelaPagosException("ERROR: EMAIL IDS CANNOT BE NULL",
                    HttpStatus.BAD_REQUEST);

        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.BAD_REQUEST);

        Map<Long, SubOriginEmailDTO> dtoMap = updateDTOList.stream()
                .collect(Collectors.toMap(SubOriginEmailDTO::getIdSubOriginEmail, Function.identity()));

        List<SubOriginEmailEntity> emailEntities = subOriginEmailRepository.findAllBySubOriginIdAndEmailId(subOriginId,
                dtoMap.keySet());

        if (emailEntities.size() != updateDTOList.size()) {
            throw new PasarelaPagosException("ERROR: COULDNT FIND SOME EMAILS",
                    HttpStatus.BAD_REQUEST);
        }

        DatosSession session = new DatosSession();

        for (var emailEntity : emailEntities) {
            var updateDTO = dtoMap.get(emailEntity.getIdSubOriginEmail());

            emailEntity.setFechaActualizacion(new Date());

            try {
                emailEntity.setUsuarioActualizacion(session.recuperaUsuario());
            } catch (UCuencaException e) {
                emailEntity.setUsuarioActualizacion("usuarioSinAuditoria");
            }

            emailEntity.setEmail(updateDTO.getEmail());
            emailEntity.setRecipientName(updateDTO.getRecipientName());
        }

        try {
            emailEntities = subOriginEmailRepository.saveAll(emailEntities);

        } catch (DataIntegrityViolationException e) {
            throw new PasarelaPagosException("Error inserting records in batch: " + e.getMessage(),
                    HttpStatus.CONFLICT);
        } catch (Exception e) {
            throw new PasarelaPagosException("Error inserting records in batch: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return subOriginMapper.emailEntityListTo(emailEntities);
    }

    @Override
    @Transactional
    public List<SubOriginEmailConfigDTO> updateEmailConfigList(Long originId, Long subOriginId,
            List<SubOriginEmailConfigDTO> updateDTOList) {

        long notValidIdCount = updateDTOList.stream()
                .map(SubOriginEmailConfigDTO::getIdEmailConfig)
                .filter(Objects::isNull)
                .count();

        if (notValidIdCount > 0)
            throw new PasarelaPagosException("ERROR: EMAILCONFIG IDS CANNOT BE NULL",
                    HttpStatus.BAD_REQUEST);

        SubOriginEntity subOriginEntity = subOriginRepository.findBySubOriginIdAndOriginId(subOriginId, originId);

        if (subOriginEntity == null)
            throw new PasarelaPagosException("ERROR: SUBORIGIN NOT FOUND",
                    HttpStatus.BAD_REQUEST);

        Map<Long, SubOriginEmailConfigDTO> dtoMap = updateDTOList.stream()
                .collect(Collectors.toMap(SubOriginEmailConfigDTO::getIdEmailConfig, Function.identity()));

        List<SubOriginEmailConfigEntity> emailConfigEntities = subOriginEmailConfigRepository
                .findAllBySubOriginIdAndConfigId(
                        subOriginId,
                        dtoMap.keySet());

        if (emailConfigEntities.size() != updateDTOList.size()) {
            throw new PasarelaPagosException("ERROR: COULDNT FIND SOME EMAILS",
                    HttpStatus.BAD_REQUEST);
        }

        List<ProductVirtualKeyEntity> virtualKeyList = new ArrayList<>();

        DatosSession session = new DatosSession();

        // Here the key body is not meant to be touched as that would mean we are
        // dealing with a different "product"
        for (var emailConfig : emailConfigEntities) {

            SubOriginEmailConfigDTO updateDTO = dtoMap.get(emailConfig.getIdEmailConfig());
            ProductVirtualKeyEntity virtualKey = emailConfig.getProduct();

            virtualKey.setIncludeOriginEmail(updateDTO.getIncludeOriginEmail());
            virtualKey.setFechaActualizacion(new Date());

            try {
                virtualKey.setUsuarioActualizacion(session.recuperaUsuario());
            } catch (UCuencaException e) {
                virtualKey.setUsuarioActualizacion("usuarioSinAuditoria");
            }

            virtualKeyList.add(virtualKey);
        }

        try {
            productVirtualKeyRepository.saveAll(virtualKeyList);

        } catch (DataIntegrityViolationException e) {
            throw new PasarelaPagosException("Error inserting records in batch: " + e.getMessage(),
                    HttpStatus.CONFLICT);
        } catch (Exception e) {
            throw new PasarelaPagosException("Error inserting records in batch: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }

        // In theory at this point there is no need for null checking since we already
        // found a config entity previously
        List<SubOriginEmailConfigEntity> configEntity = subOriginEmailConfigRepository.findAllById(dtoMap.keySet());

        return subOriginMapper.emailConfigEntityListTo(configEntity);
    }

}
