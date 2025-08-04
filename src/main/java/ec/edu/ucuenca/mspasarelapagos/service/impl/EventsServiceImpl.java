package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.function.Function;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.EventMapper;
import ec.edu.ucuenca.mspasarelapagos.components.gatewayEventHandler.GatewayEventHandler;
import ec.edu.ucuenca.mspasarelapagos.model.dto.EventBreakerDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.EventBreakerEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.EventEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;
import ec.edu.ucuenca.mspasarelapagos.repository.EventBreakRepository;
import ec.edu.ucuenca.mspasarelapagos.service.EventsService;
import ec.edu.ucuenca.mspasarelapagos.service.ProductVirtualKeyService;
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
    private final EventBreakRepository eventBreakRepository;
    private final EventMapper eventsMapper;
    private final ProductVirtualKeyService productVirtualKeyService;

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

    @Override
    public List<EventBreakerDTO> listEventBrakers(List<ProductVirtualKeyBodyDTO> keyList) {

        if (keyList == null || keyList.isEmpty()) {
            log.info("SEARCHING ALL BREAKERS");
            List<EventBreakerEntity> eventsList = eventBreakRepository.findAll();
            log.info("CALLING BREAK MAPPERS");
            return eventsMapper.toListDTO(eventsList);
        }

        ObjectMapper mapper = new ObjectMapper();

        List<ProductVirtualKeyEntity> productKeys = keyList.stream().map((key) -> {

            Map<String, Object> keyBody = mapper.convertValue(key, new TypeReference<Map<String, Object>>() {
            });

            return productVirtualKeyService.getVirtualKey(keyBody);

        }).filter(Objects::nonNull).toList();

        List<EventBreakerEntity> eventsList = eventBreakRepository.findByVirtualKey(productKeys);
        return eventsMapper.toListDTO(eventsList);
    }

}
