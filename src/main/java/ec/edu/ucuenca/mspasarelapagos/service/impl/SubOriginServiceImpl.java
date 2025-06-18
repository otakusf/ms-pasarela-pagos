package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.SubOriginMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateEmailConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateSubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateVirtualKeyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginEmailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailConfigEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.SubOriginEmailConfigRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.SubOriginEmailRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.SubOriginRepository;
import ec.edu.ucuenca.mspasarelapagos.service.ProductVirtualKeyService;
import ec.edu.ucuenca.mspasarelapagos.service.SubOriginService;
import ec.edu.ucuenca.util.exception.UCuencaException;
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
    private final ProductVirtualKeyService productVirtualKeyService;
    private final SubOriginEmailConfigRepository subOriginEmailConfigRepository;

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

        if (!emailConfigDTO.getKeyBody().containsKey("configType"))
            throw new PasarelaPagosException("ERROR: CONFIG TYPE NOT PRESENT IN KEY BODY",
                    HttpStatus.BAD_REQUEST);

        ProductVirtualKeyEntity virtualKey = productVirtualKeyService.getVirtualKey(originId,
                emailConfigDTO.getKeyBody());

        if (virtualKey == null) {
            String configType = emailConfigDTO.getKeyBody().get("configType").toString();
            CreateVirtualKeyDTO createVirtual = CreateVirtualKeyDTO.builder()
                    .originId(originId)
                    .keyBody(emailConfigDTO.getKeyBody()).keyType(configType)
                    .includeOriginEmail(emailConfigDTO.getIncludeOriginEmail())
                    .build();
            virtualKey = productVirtualKeyService.createVirtualKey(createVirtual);
        }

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

        return subOriginMapper.configEmailEntityTo(emailConfigEntity);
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

        return subOriginMapper.configEmailEntityTo(configEntity);
    }

}
