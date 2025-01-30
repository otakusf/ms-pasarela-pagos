package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.entity.ClientSessionEntity;

import java.util.List;

public interface ClientSessionService {
    ClientSessionEntity isSessionValid(String sessionId);
    void createSession(String idClientSession, List<String> pendingIdPayments);
}
