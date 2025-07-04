package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.entity.EventEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;

/**
 * Class service to Origin
 * 
 * @author david.penafiel
 * @version 1.0
 */
public interface EventsService {

    EventEntity saveEvent(GatewayEventType type, PaymentEntity payment);

}
