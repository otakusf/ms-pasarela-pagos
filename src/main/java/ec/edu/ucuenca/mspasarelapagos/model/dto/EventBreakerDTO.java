package ec.edu.ucuenca.mspasarelapagos.model.dto;

import java.time.LocalDateTime;

import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Builder
@Getter
@Setter
public class EventBreakerDTO {
    private Long idEventBreaker;
    private GatewayEventType eventType;
    private ProductVirtualKeyBodyDTO virtualKey;
    private int currentCount;
    private LocalDateTime lastEventAt;
    private Boolean cleared;
    private Boolean notified;
}
