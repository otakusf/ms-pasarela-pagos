package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateSubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.OriginDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEntity;
import ec.edu.ucuenca.mspasarelapagos.service.OriginService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Class Origin controller by different process crud by origin
 * 
 * @author mayra.llanos
 * @version 1.0.0
 */
@Service
@RestController
@RequiredArgsConstructor
@RequestMapping("/origin")
public class OriginController {

    private final OriginService originService;

    /**
     * Method that creates origin by object origin
     * 
     * @param origin
     * @return origin
     */
    @PostMapping()
    public ResponseEntity<OriginDto> createOrigin(@Valid @RequestBody OriginDto origin) {
        OriginDto newOrigin = originService.createOrigin(origin);
        return ResponseEntity.ok().body(newOrigin);
    }

    // @PostMapping("/{originId}/sub-origin")
    // public ResponseEntity<?> createSubOrigin(@PathVariable("originId") Long
    // originId,
    // @Valid @RequestBody CreateSubOriginDTO origin) {
    // OriginDto newOrigin = originService.createOrigin(origin);
    // return ResponseEntity.ok().body(newOrigin);
    // }

    @GetMapping("/{originId}/sub-origins")
    public ResponseEntity<?> getSubOrigins(@PathVariable("originId") Long originId,
            @Valid @RequestBody OriginDto origin) {
        OriginDto newOrigin = originService.createOrigin(origin);
        return ResponseEntity.ok().body(newOrigin);
    }

    @PostMapping("/{originId}/sub-origin/{subOriginId}/email")
    public ResponseEntity<?> addSubOriginEmail(@PathVariable("originId") Long originId,
            @Valid @RequestBody OriginDto origin) {
        OriginDto newOrigin = originService.createOrigin(origin);
        return ResponseEntity.ok().body(newOrigin);
    }

    @GetMapping("/{originId}/sub-origin/{subOriginId}/emails")
    public ResponseEntity<?> getSubOriginEmails(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId) {
        // OriginDto newOrigin = originService.createOrigin(origin);
        return ResponseEntity.ok().body(new Object());
    }

    @PostMapping("/{originId}/sub-origin/{subOriginId}/email-config")
    public ResponseEntity<?> addSubOriginEmailConfig(@PathVariable("originId") Long originId,
            @Valid @RequestBody OriginDto origin) {
        OriginDto newOrigin = originService.createOrigin(origin);
        return ResponseEntity.ok().body(newOrigin);
    }

    @GetMapping("/{originId}/sub-origin/{subOriginId}/email-configs")
    public ResponseEntity<?> getSubOriginEmailConfigs(@PathVariable("originId") Long originId,
            @Valid @RequestBody OriginDto origin) {
        OriginDto newOrigin = originService.createOrigin(origin);
        return ResponseEntity.ok().body(newOrigin);
    }

}
