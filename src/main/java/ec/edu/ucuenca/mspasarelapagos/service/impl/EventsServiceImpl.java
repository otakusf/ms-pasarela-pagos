package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.function.Function;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.EventMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.ProductVirtualKeyMapper;
import ec.edu.ucuenca.mspasarelapagos.components.gatewayEventHandler.GatewayEventHandler;
import ec.edu.ucuenca.mspasarelapagos.model.dto.EventBreakerDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.EventBreakerEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.EventEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;
import ec.edu.ucuenca.mspasarelapagos.repository.EventBreakRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.EventRepository;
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
    private final EventRepository eventRepository;
    private final EventMapper eventsMapper;
    private final ProductVirtualKeyService productVirtualKeyService;
    private final ProductVirtualKeyMapper virtualKeyMapper;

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
    public Boolean isBreakActive(ProductVirtualKeyBodyDTO virtualKeyDto) {

        // ObjectMapper mapper = new ObjectMapper();

        // Map<String, Object> keyBody = mapper.convertValue(virtualKeyDto, new
        // TypeReference<Map<String, Object>>() {
        // });
        ProductVirtualKeyBody keyBody = virtualKeyMapper.toKeyBody(virtualKeyDto);

        ProductVirtualKeyEntity virtualKey = productVirtualKeyService.getVirtualKey(keyBody);

        if (virtualKey == null || virtualKey.getAllowBrokenEnrollment()) {
            log.info("Virtual key null or with allow broken enable, returning true");
            return false;
        }

        log.info("Looking for breaker");
        EventBreakerEntity breaker = eventBreakRepository.findActiveByVirtualKey(virtualKey);
        log.info("Repository got breaker with id " + (breaker == null ? "- actually no breaker found"
                : breaker.getIdEventBreaker().toString()));

        // We want to know if we have an active breaker
        return breaker != null;
    }

    @Override
    public List<EventBreakerDTO> listEventBreaker(List<ProductVirtualKeyBodyDTO> keyList) {

        if (keyList == null || keyList.isEmpty()) {
            List<EventBreakerEntity> eventsList = eventBreakRepository.findAll();
            List<EventBreakerDTO> dtoList = new ArrayList<>();
            for (EventBreakerEntity breaker : eventsList) {
                var payments = eventRepository.findBreakPaymentsByProductKey(breaker.getVirtualKey());
                var dto = eventsMapper.toDTO(breaker);
                dto.setPayments(payments);
                dtoList.add(dto);
            }
            return dtoList;
        }

        List<ProductVirtualKeyEntity> productKeys = keyList.stream().map((ProductVirtualKeyBodyDTO key) -> {

            ProductVirtualKeyBody keyBody = virtualKeyMapper.toKeyBody(key);

            return productVirtualKeyService.getVirtualKey(keyBody);

        }).filter(Objects::nonNull).toList();

        List<EventBreakerEntity> eventsList = eventBreakRepository.findByVirtualKey(productKeys);
        List<EventBreakerDTO> dtoList = new ArrayList<>();
        for (EventBreakerEntity breaker : eventsList) {
            var payments = eventRepository.findBreakPaymentsByProductKey(breaker.getVirtualKey());
            var dto = eventsMapper.toDTO(breaker);
            dto.setPayments(payments);
            dtoList.add(dto);
        }

        return dtoList;
    }

}
