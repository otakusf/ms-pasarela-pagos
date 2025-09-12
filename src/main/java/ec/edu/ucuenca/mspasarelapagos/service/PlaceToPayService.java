package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.AuthRequest;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.CreateSessionResponse;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.PaymentRequest;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.QuerySessionResponse;

public interface PlaceToPayService {
    AuthRequest login();

    CreateSessionResponse createSession(PaymentRequest payment,
                                        String returnUrl,
                                        String ipAddress,
                                        String userAgent, Long idPaymentOrder);

    QuerySessionResponse querySession(Long requestId);

    boolean isValidSession(Long requestId, String referenceCode);
}
