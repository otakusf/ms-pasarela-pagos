package ec.edu.ucuenca.mspasarelapagos.components.gatewayEventHandler;

import ec.edu.ucuenca.mspasarelapagos.model.entity.EventEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;

public interface GatewayEventHandler {
    GatewayEventType getEventType(); // each implementation identifies its type

    EventEntity handleEvent(PaymentEntity payment);
}
