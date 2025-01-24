package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.entity.ClientSessionEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.ClientSessionRepository;
import ec.edu.ucuenca.mspasarelapagos.service.ClientSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClientSessionServiceImpl implements ClientSessionService {
    private final ClientSessionRepository clientSessionRepository;

    @Override
    public boolean isSessionValid(String sessionId) {
        // Buscar la sesión por ID
        Optional<ClientSessionEntity> optionalSession = clientSessionRepository.findById(sessionId);

        // Verificar si la sesión existe y es válida
        return optionalSession.isPresent(); // o cualquier otra lógica de validación
    }

    @Override
    public ClientSessionEntity createSession(ClientSessionEntity clientSessionEntity) {
        // Guardar la sesión en la base de datos
        return clientSessionRepository.save(clientSessionEntity);
    }
}
