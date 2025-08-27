package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.function.Function;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.EventMapper;
import ec.edu.ucuenca.mspasarelapagos.components.gatewayEventHandler.GatewayEventHandler;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.EventBreakerDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.EventBreakerEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.EventEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;
import ec.edu.ucuenca.mspasarelapagos.model.projections.BreakPaymentProjection;
import ec.edu.ucuenca.mspasarelapagos.repository.EventBreakRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.EventRepository;
import ec.edu.ucuenca.mspasarelapagos.service.BannerService;
import ec.edu.ucuenca.mspasarelapagos.service.EventClearService;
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
public class EventClearServiceImpl implements EventClearService {

    private final EventBreakRepository eventBreakRepository;
    private final EventRepository eventRepository;
    private final BannerService bannerService;

    @Override
    public List<BreakPaymentProjection> clearEventBreaker(Long breakId, List<BreakPaymentProjection> skipList) {

        EventBreakerEntity breaker = eventBreakRepository.findByEventBrakerId(breakId);

        if (breaker == null) {
            log.error("ERROR, BREAKER NOT FOUND");
            throw new PasarelaPagosException("ERROR, BREAKER NOT FOUND",
                    HttpStatus.NOT_FOUND);
        }

        if (breaker.getCleared()) {
            log.error("ERROR, BREAKER ALREADY CLEARED");
            throw new PasarelaPagosException("ERROR, BREAKER ALREADY CLEARED",
                    HttpStatus.BAD_REQUEST);
        }

        ProductVirtualKeyEntity virtualKeyEntity = breaker.getVirtualKey();

        List<EventEntity> eventList = eventRepository.findByProductKeyAndEventType(virtualKeyEntity,
                GatewayEventType.ENROLLENT_FAIL);

        DatosSession session = new DatosSession();
        String user;

        try {
            user = session.recuperaUsuario();
        } catch (Exception e) {
            user = "usuarioSinAuditoria";
        }

        Date currentDate = new Date();

        breaker.setCleared(true);
        breaker.setFechaActualizacion(currentDate);
        breaker.setUsuarioActualizacion(user);

        for (var event : eventList) {
            event.setCleared(true);
            event.setFechaActualizacion(currentDate);
            event.setUsuarioActualizacion(user);

        }

        eventBreakRepository.save(breaker);
        eventRepository.saveAll(eventList);

        log.info("EVENTS CLEARED");
        log.info("Skiping {} orders: {}",
                skipList.size(),
                skipList.stream()
                        .map(BreakPaymentProjection::getPaymentOrderId)
                        .collect(Collectors.toList()));

        List<Long> skipPaymentIdList = skipList.stream().map(BreakPaymentProjection::getPaymentId).toList();
        List<Long> retryPaymentIds = eventList.stream().map((event) -> event.getPayment().getIdPayment())
                .filter((paymentId) -> {
                    return !skipPaymentIdList.contains(paymentId);
                }).toList();

        log.info("STARTING BACKGROUND RETRY: " + retryPaymentIds.size());
        this.bannerService.backgroundRetryEducationEnrollment(retryPaymentIds);

        return skipList;
    }

    // @Override
    // public EventBreakerDTO allowBrokenEvent(Long breakId) {

    // EventBreakerEntity breaker =
    // eventBreakRepository.findByEventBrakerId(breakId);

    // if (breaker == null) {
    // log.error("ERROR, BREAKER NOT FOUND");
    // throw new PasarelaPagosException("ERROR, BREAKER NOT FOUND",
    // HttpStatus.NOT_FOUND);
    // }

    // if (breaker.getCleared()) {
    // log.error("ERROR, BREAKER ALREADY CLEARED");
    // throw new PasarelaPagosException("ERROR, BREAKER ALREADY CLEARED",
    // HttpStatus.BAD_REQUEST);
    // }

    // ProductVirtualKeyEntity virtualKeyEntity = breaker.getVirtualKey();

    // List<EventEntity> eventList =
    // eventRepository.findByProductKeyAndEventType(virtualKeyEntity,
    // GatewayEventType.ENROLLENT_FAIL);

    // DatosSession session = new DatosSession();
    // String user;

    // try {
    // user = session.recuperaUsuario();
    // } catch (Exception e) {
    // user = "usuarioSinAuditoria";
    // }

    // Date currentDate = new Date();

    // breaker.setCleared(true);
    // breaker.setFechaActualizacion(currentDate);
    // breaker.setUsuarioActualizacion(user);

    // for (var event : eventList) {
    // event.setCleared(true);
    // event.setFechaActualizacion(currentDate);
    // event.setUsuarioActualizacion(user);

    // }

    // eventBreakRepository.save(breaker);
    // eventRepository.saveAll(eventList);

    // log.info("EVENTS CLEARED");
    // log.info("Skiping {} orders: {}",
    // skipList.size(),
    // skipList.stream()
    // .map(BreakPaymentProjection::getPaymentOrderId)
    // .collect(Collectors.toList()));

    // List<Long> skipPaymentIdList =
    // skipList.stream().map(BreakPaymentProjection::getPaymentId).toList();
    // List<Long> retryPaymentIds = eventList.stream().map((event) ->
    // event.getPayment().getIdPayment())
    // .filter((paymentId) -> {
    // return !skipPaymentIdList.contains(paymentId);
    // }).toList();

    // log.info("STARTING BACKGROUND RETRY: " + retryPaymentIds.size());
    // this.bannerService.backgroundRetryEducationEnrollment(retryPaymentIds);

    // return null;
    // }

}
