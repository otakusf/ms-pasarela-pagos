package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import java.util.function.Function;
import ec.edu.ucuenca.mspasarelapagos.components.gatewayEventHandler.GatewayEventHandler;
import ec.edu.ucuenca.mspasarelapagos.model.entity.EventEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;
import ec.edu.ucuenca.mspasarelapagos.service.EventsService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Class service to Origin
 * 
 * @author mayra.llanos
 * @version 1.0
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class EventsServiceImpl implements EventsService {

    private final List<GatewayEventHandler> handlers;
    private Map<GatewayEventType, GatewayEventHandler> handlersMap;

    @PostConstruct
    public void initEventHandlerMap() {
        this.handlersMap = handlers.stream()
                .collect(Collectors.toMap(GatewayEventHandler::getEventType, Function.identity()));
    }

    @Override
    public EventEntity saveEvent(GatewayEventType type, PaymentEntity payment) {
        // TODO: Use a default handler for non especial events
        GatewayEventHandler handler = handlersMap.get(type);
        return handler.handleEvent(payment);
    }

}
