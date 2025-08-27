package ec.edu.ucuenca.mspasarelapagos.service;

import java.util.List;

import ec.edu.ucuenca.mspasarelapagos.model.dto.EventBreakerDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.EventEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;
import ec.edu.ucuenca.mspasarelapagos.model.projections.BreakPaymentProjection;

/**
 * Class service to Origin
 * 
 * @author david.penafiel
 * @version 1.0
 */
public interface EventsService {

    EventEntity saveEvent(GatewayEventType type, PaymentEntity payment);

    List<EventBreakerDTO> listEventBreaker(List<ProductVirtualKeyBodyDTO> keyList);

}
