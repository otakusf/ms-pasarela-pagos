package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.AuthRequest;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.CreateSessionResponse;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.PaymentRequest;

public interface PlaceToPayService {
    AuthRequest login();

    CreateSessionResponse createSession(PaymentRequest payment,
                                        String returnUrl,
                                        String ipAddress,
                                        String userAgent);
}
