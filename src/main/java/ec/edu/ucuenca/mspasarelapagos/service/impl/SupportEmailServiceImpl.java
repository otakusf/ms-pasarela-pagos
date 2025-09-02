package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.SupportEmailMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SupportEmailDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SupportEmailEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.SupportEmailRepository;
import ec.edu.ucuenca.mspasarelapagos.service.SupportEmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
@Service
public class SupportEmailServiceImpl implements SupportEmailService {

    private final SupportEmailRepository supportEmailRepository;
    private final OriginRepository originRepository;
    private final SupportEmailMapper supportEmailMapper;

    @Override
    public SupportEmailDto findById(Long id) {
        SupportEmailEntity entity = supportEmailRepository.findById(id)
                .orElseThrow(() -> new PasarelaPagosException("Support email not found with id: " + id,
                        HttpStatus.NOT_FOUND));
        return supportEmailMapper.toDto(entity);
    }

    @Override
    public SupportEmailDto create(SupportEmailDto request) {
        // Verify origin exists
        OriginEntity origin = originRepository.findById(request.getOriginId())
                .orElseThrow(() -> new PasarelaPagosException("Origin not found with id: " + request.getOriginId(),
                        HttpStatus.NOT_FOUND));

        SupportEmailEntity entity = supportEmailMapper.toEntity(request);
        entity.setAllowUIDelete(true);
        entity.setOrigin(origin);
        entity.setFechaCreacion(new Date());

        DatosSession session = new DatosSession();
        try {
            entity.setUsuarioCreacion(session.recuperaUsuario());
        } catch (Exception e) {
            // NOTE: IN THEORY this is not necessary compiling actually is
            entity.setUsuarioCreacion("usuarioSinAuditoria");
        }

        SupportEmailEntity savedEntity = supportEmailRepository.save(entity);
        return supportEmailMapper.toDto(savedEntity);
    }

    @Override
    public SupportEmailDto update(SupportEmailDto request) {

        if (request.getIdSupportEmail() == null)
            throw new PasarelaPagosException("Support email id cannot be null",
                    HttpStatus.BAD_REQUEST);

        SupportEmailEntity existingEntity = supportEmailRepository.findById(request.getIdSupportEmail())
                .orElseThrow(() -> new PasarelaPagosException(
                        "Support email not found with id: " + request.getIdSupportEmail(),
                        HttpStatus.NOT_FOUND));

        // Verify origin exists if provided
        if (request.getOriginId() != null) {
            originRepository.findById(request.getOriginId())
                    .orElseThrow(() -> new PasarelaPagosException(
                            "Origin not found with id: " + request.getOriginId(),
                            HttpStatus.NOT_FOUND));
        }

        // Update fields
        if (request.getEmail() != null) {
            existingEntity.setEmail(request.getEmail());
        }
        if (request.getRecipientName() != null) {
            existingEntity.setRecipientName(request.getRecipientName());
        }

        existingEntity.setFechaActualizacion(new Date());
        DatosSession session = new DatosSession();
        try {
            existingEntity.setUsuarioActualizacion(session.recuperaUsuario());
        } catch (Exception e) {
            // NOTE: IN THEORY this is not necessary compiling actually is
            existingEntity.setUsuarioActualizacion("usuarioSinAuditoria");
        }

        SupportEmailEntity updatedEntity = supportEmailRepository.save(existingEntity);
        return supportEmailMapper.toDto(updatedEntity);
    }

    @Override
    public void delete(Long id) {
        SupportEmailEntity entity = supportEmailRepository.findById(id)
                .orElseThrow(() -> new PasarelaPagosException(
                        "Support email not found with id: " + id,
                        HttpStatus.NOT_FOUND));

        if (!entity.isAllowUIDelete()) {
            throw new RuntimeException("This support email cannot be deleted via UI");
        }

        entity.setFechaActualizacion(new Date());
        entity.setEstaActivo("N");
        DatosSession session = new DatosSession();
        try {
            entity.setUsuarioActualizacion(session.recuperaUsuario());
        } catch (Exception e) {
            // NOTE: IN THEORY this is not necessary compiling actually is
            entity.setUsuarioActualizacion("usuarioSinAuditoria");
        }

        supportEmailRepository.save(entity);
    }

    @Override
    public List<SupportEmailDto> findByOriginId(Long originId) {

        originRepository.findById(originId)
                .orElseThrow(() -> new PasarelaPagosException("Origin not found with id: " + originId,
                        HttpStatus.NOT_FOUND));

        return supportEmailRepository.findByOriginId(originId).stream()
                .map(supportEmailMapper::toDto)
                .collect(Collectors.toList());
    }
}
