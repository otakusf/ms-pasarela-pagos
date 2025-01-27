package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.entity.ClientSessionEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.ClientSessionRepository;
import ec.edu.ucuenca.mspasarelapagos.service.ClientSessionService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClientSessionServiceImpl implements ClientSessionService {
    private final ClientSessionRepository clientSessionRepository;

    @Override
    public ClientSessionEntity isSessionValid(String sessionId) {
        // Buscar la sesión por ID y lanzar una excepción si no se encuentra
        return clientSessionRepository.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("Session not found with ID: " + sessionId));
    }

    @Override
    public void createSession(ClientSessionEntity clientSessionEntity) {
        // Guardar la sesión en la base de datos
        clientSessionRepository.save(clientSessionEntity);
    }
}
