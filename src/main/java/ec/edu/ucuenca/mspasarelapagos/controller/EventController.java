package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.AutoDiscountConfigCreateDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.AutoDiscountConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.EventBreakerDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.TypeCouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;
import ec.edu.ucuenca.mspasarelapagos.service.AutomaticDiscountConfigService;
import ec.edu.ucuenca.mspasarelapagos.service.EventsService;
import ec.edu.ucuenca.mspasarelapagos.service.TypeCouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class type coupon controller by different process crud by type coupon
 * 
 * @author mayra.llanos
 * @version 1.0.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/event")
public class EventController {
    private final EventsService eventsService;

    @PostMapping("/find/breaker")
    public ResponseEntity<List<EventBreakerDTO>> fetchAllConfigs(
            @RequestBody List<ProductVirtualKeyBodyDTO> keyBodyList) {
        return ResponseEntity.ok().body(eventsService.listEventBrakers(keyBodyList));
    }

    /**
     * Method to create a type coupon
     * 
     * @param typeCoupon, object type coupon
     * @return typeCoupon, new type coupon
     */
    // @PostMapping("/createAutoConfig/origin/{originId}/coupon/{couponId}")
    // public ResponseEntity<?> createTypeCoupon(@PathVariable Long originId,
    // @PathVariable Long couponId,
    // @Valid @RequestBody AutoDiscountConfigCreateDTO config) {
    // return ResponseEntity.ok().body(
    // autoConfigService.createConfig(couponId, originId, config));
    // }
}
