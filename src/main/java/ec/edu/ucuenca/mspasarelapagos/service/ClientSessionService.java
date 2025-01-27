package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.entity.ClientSessionEntity;

public interface ClientSessionService {
    ClientSessionEntity isSessionValid(String sessionId);
    void createSession(ClientSessionEntity clientSessionEntity);
}
