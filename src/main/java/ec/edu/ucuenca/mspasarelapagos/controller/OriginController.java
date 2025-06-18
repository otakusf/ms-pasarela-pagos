package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateEmailConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateSubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.OriginDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginEmailConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginEmailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEntity;
import ec.edu.ucuenca.mspasarelapagos.service.OriginService;
import ec.edu.ucuenca.mspasarelapagos.service.SubOriginService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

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
    private final SubOriginService subOriginService;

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

    @PostMapping("/{originId}/sub-origin")
    public ResponseEntity<SubOriginDTO> createSubOrigin(@PathVariable("originId") Long originId,
            @Valid @RequestBody CreateSubOriginDTO createDto) {
        SubOriginDTO newSubOrigin = subOriginService.createSubOrigin(originId, createDto);
        return ResponseEntity.ok().body(newSubOrigin);
    }

    @GetMapping("/{originId}/sub-origins")
    public ResponseEntity<List<SubOriginDTO>> getSubOrigins(@PathVariable("originId") Long originId) {
        List<SubOriginDTO> subOrigins = subOriginService.getSubOrigins(originId);
        return ResponseEntity.ok(subOrigins);
    }

    @PostMapping("/{originId}/sub-origin/{subOriginId}/email")
    public ResponseEntity<SubOriginEmailDTO> addSubOriginEmail(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId,
            @Valid @RequestBody SubOriginEmailDTO email) {
        SubOriginEmailDTO newEmail = subOriginService.addEmail(originId, subOriginId, email);
        return ResponseEntity.ok().body(newEmail);
    }

    @GetMapping("/{originId}/sub-origin/{subOriginId}/emails")
    public ResponseEntity<?> getSubOriginEmails(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId) {
        List<SubOriginEmailDTO> emails = subOriginService.getSubOriginEmails(originId, subOriginId);
        return ResponseEntity.ok().body(emails);
    }

    @PostMapping("/{originId}/sub-origin/{subOriginId}/email-config")
    public ResponseEntity<SubOriginEmailConfigDTO> addSubOriginEmailConfig(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId,
            @Valid @RequestBody CreateEmailConfigDTO emailConfigDTO) {
        SubOriginEmailConfigDTO newConfig = subOriginService.addEmailConfig(originId, subOriginId, emailConfigDTO);
        return ResponseEntity.ok().body(newConfig);
    }

    @GetMapping("/{originId}/sub-origin/{subOriginId}/email-configs")
    public ResponseEntity<List<SubOriginEmailConfigDTO>> getSubOriginEmailConfigs(
            @PathVariable("originId") Long originId, @PathVariable("subOriginId") Long subOriginId) {
        List<SubOriginEmailConfigDTO> configs = subOriginService.getSubOriginEmailConfigs(originId, subOriginId);
        return ResponseEntity.ok().body(configs);
    }

}
