package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.entity.ClientSessionEntity;

public interface ClientSessionService {
    boolean isSessionValid(String sessionId);
    ClientSessionEntity createSession(ClientSessionEntity clientSessionEntity);
}
