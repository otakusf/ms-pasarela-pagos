package ec.edu.ucuenca.mspasarelapagos.service;

import java.util.List;

import ec.edu.ucuenca.mspasarelapagos.model.dto.EventBreakerDTO;
import ec.edu.ucuenca.mspasarelapagos.model.projections.BreakPaymentProjection;

/**
 * Class service to Origin
 * 
 * @author david.penafiel
 * @version 1.0
 */
public interface EventClearService {

    List<BreakPaymentProjection> clearEventBreaker(Long breakerId, List<BreakPaymentProjection> skipList);

    // EventBreakerDTO allowBrokenEvent(Long breakerId);
}
