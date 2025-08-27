package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.EventBreakerDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.projections.BreakPaymentProjection;
import ec.edu.ucuenca.mspasarelapagos.service.EventClearService;
import ec.edu.ucuenca.mspasarelapagos.service.EventsService;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class type coupon controller by different process crud by type coupon
 * 
 * @author david.penafiel
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/event")
public class EventController {
    private final EventsService eventsService;
    private final EventClearService eventClearService;

    @PostMapping("/find/breaker")
    public ResponseEntity<List<EventBreakerDTO>> fetchAllConfigs(
            @RequestBody List<ProductVirtualKeyBodyDTO> keyBodyList) {
        return ResponseEntity.ok().body(eventsService.listEventBreaker(keyBodyList));
    }

    @PutMapping("/{breakId}/clear")
    public ResponseEntity<List<BreakPaymentProjection>> clearEvent(
            @PathVariable Long breakId,
            @RequestBody List<BreakPaymentProjection> skipEvents) {
        return ResponseEntity.ok().body(eventClearService.clearEventBreaker(breakId, skipEvents));
    }

}
