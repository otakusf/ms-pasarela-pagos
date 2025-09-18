package ec.edu.ucuenca.mspasarelapagos.controller;

import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateEmailConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateSubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.OriginDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginEmailConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SubOriginEmailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.SupportEmailDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateOriginDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateSubOriginDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateSubOriginEmailConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.UpdateSubOriginEmailDTO;
import ec.edu.ucuenca.mspasarelapagos.service.OriginService;
import ec.edu.ucuenca.mspasarelapagos.service.SubOriginService;
import ec.edu.ucuenca.mspasarelapagos.service.SupportEmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
    private final SupportEmailService supportEmailService;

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

    @GetMapping("/{originId}")
    public ResponseEntity<OriginDto> getOrigin(@PathVariable("originId") Long originId) {
        OriginDto origin = originService.getOrigin(originId);
        return ResponseEntity.ok().body(origin);
    }

    @GetMapping("/unit-id/{unitId}")
    public ResponseEntity<OriginDto> getOriginByUnitId(@PathVariable("unitId") Long unitId) {
        OriginDto origin = originService.getOriginByUnitId(unitId);
        return ResponseEntity.ok().body(origin);
    }

    @PutMapping("/{originId}")
    public ResponseEntity<OriginDto> updateOrigin(@PathVariable("originId") Long originId,
            @Valid @RequestBody UpdateOriginDto origin) {
        OriginDto updatedOrigin = originService.updateOrigin(originId, origin);
        return ResponseEntity.ok().body(updatedOrigin);
    }

    @PostMapping("/{originId}/sub-origin")
    public ResponseEntity<SubOriginDTO> createSubOrigin(@PathVariable("originId") Long originId,
            @Valid @RequestBody CreateSubOriginDTO createDto) {
        SubOriginDTO newSubOrigin = subOriginService.createSubOrigin(originId, createDto);
        return ResponseEntity.ok().body(newSubOrigin);
    }

    @DeleteMapping("/{originId}/sub-origin/{subOriginId}")
    public ResponseEntity<SubOriginDTO> deleteSubOrigin(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId) {
        SubOriginDTO deletedSubOrigin = subOriginService.deleteSubOrigin(originId, subOriginId);
        return ResponseEntity.ok().body(deletedSubOrigin);
    }

    @PutMapping("/{originId}/sub-origin/{subOriginId}")
    public ResponseEntity<SubOriginDTO> updateSubOrigin(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId,
            @Valid @RequestBody UpdateSubOriginDTO updateDTO) {
        SubOriginDTO updatedSubOrigin = subOriginService.updateSubOrigin(originId, subOriginId, updateDTO);
        return ResponseEntity.ok().body(updatedSubOrigin);
    }

    @GetMapping("/{originId}/sub-origins")
    public ResponseEntity<List<SubOriginDTO>> getSubOrigins(@PathVariable("originId") Long originId) {
        List<SubOriginDTO> subOrigins = subOriginService.getSubOrigins(originId);
        return ResponseEntity.ok(subOrigins);
    }

    @DeleteMapping("/{originId}/sub-origin/{subOriginId}/email/{emailId}")
    public ResponseEntity<SubOriginEmailDTO> addSubOriginEmail(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId,
            @PathVariable("emailId") Long emailId) {
        SubOriginEmailDTO deletedEmail = subOriginService.deleteEmail(originId, subOriginId, emailId);
        return ResponseEntity.ok().body(deletedEmail);
    }

    @PutMapping("/{originId}/sub-origin/{subOriginId}/email/{emailId}")
    public ResponseEntity<SubOriginEmailDTO> updateSubOriginEmail(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId,
            @PathVariable("emailId") Long emailId,
            @Valid @RequestBody UpdateSubOriginEmailDTO updateDTO) {
        SubOriginEmailDTO updatedSubOriginEmail = subOriginService.updateEmail(originId, subOriginId, emailId,
                updateDTO);
        return ResponseEntity.ok().body(updatedSubOriginEmail);
    }

    @PutMapping("/{originId}/sub-origin/{subOriginId}/emails")
    public ResponseEntity<List<SubOriginEmailDTO>> updateSubOriginEmails(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId,
            @Valid @RequestBody List<SubOriginEmailDTO> updateDTOList) {
        List<SubOriginEmailDTO> updatedSubOriginEmail = subOriginService.updateEmailList(originId, subOriginId,
                updateDTOList);
        return ResponseEntity.ok().body(updatedSubOriginEmail);
    }

    @PostMapping("/{originId}/sub-origin/{subOriginId}/email")
    public ResponseEntity<SubOriginEmailDTO> addSubOriginEmail(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId,
            @Valid @RequestBody SubOriginEmailDTO email) {
        SubOriginEmailDTO newEmail = subOriginService.addEmail(originId, subOriginId, email);
        return ResponseEntity.ok().body(newEmail);
    }

    @PostMapping("/{originId}/sub-origin/{subOriginId}/emails")
    public ResponseEntity<List<SubOriginEmailDTO>> addSubOriginEmailList(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId,
            @Valid @RequestBody List<SubOriginEmailDTO> emails) {
        List<SubOriginEmailDTO> newEmails = subOriginService.addEmailList(originId, subOriginId, emails);
        return ResponseEntity.ok().body(newEmails);
    }

    @GetMapping("/{originId}/sub-origin/{subOriginId}/emails")
    public ResponseEntity<List<SubOriginEmailDTO>> getSubOriginEmails(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId) {
        List<SubOriginEmailDTO> emails = subOriginService.getSubOriginEmails(originId, subOriginId);
        return ResponseEntity.ok().body(emails);
    }

    @DeleteMapping("/{originId}/sub-origin/{subOriginId}/email-config/{configId}")
    public ResponseEntity<SubOriginEmailConfigDTO> deleteSubOriginEmailConfig(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId,
            @PathVariable("configId") Long configId) {
        SubOriginEmailConfigDTO deletedConfig = subOriginService.deleteEmailConfig(originId, subOriginId, configId);
        return ResponseEntity.ok().body(deletedConfig);
    }

    @PutMapping("/{originId}/sub-origin/{subOriginId}/email-config/{configId}")
    public ResponseEntity<SubOriginEmailConfigDTO> updateSubOriginEmailConfig(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId,
            @PathVariable("configId") Long configId,
            @Valid @RequestBody UpdateSubOriginEmailConfigDTO updateDTO) {
        SubOriginEmailConfigDTO updatedConfig = subOriginService.updateEmailConfig(originId, subOriginId, configId,
                updateDTO);
        return ResponseEntity.ok().body(updatedConfig);
    }

    @PutMapping("/{originId}/sub-origin/{subOriginId}/email-configs")
    public ResponseEntity<List<SubOriginEmailConfigDTO>> updateSubOriginEmailConfigList(
            @PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId,
            @Valid @RequestBody List<SubOriginEmailConfigDTO> updateDTO) {
        List<SubOriginEmailConfigDTO> updatedConfigs = subOriginService.updateEmailConfigList(originId, subOriginId,
                updateDTO);
        return ResponseEntity.ok().body(updatedConfigs);
    }

    @PostMapping("/{originId}/sub-origin/{subOriginId}/email-config")
    public ResponseEntity<SubOriginEmailConfigDTO> addSubOriginEmailConfig(@PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId,
            @Valid @RequestBody CreateEmailConfigDTO emailConfigDTO) {
        SubOriginEmailConfigDTO newConfig = subOriginService.addEmailConfig(originId, subOriginId, emailConfigDTO);
        return ResponseEntity.ok().body(newConfig);
    }

    @PostMapping("/{originId}/sub-origin/{subOriginId}/email-configs")
    public ResponseEntity<List<SubOriginEmailConfigDTO>> addSubOriginEmailConfigList(
            @PathVariable("originId") Long originId,
            @PathVariable("subOriginId") Long subOriginId,
            @Valid @RequestBody List<CreateEmailConfigDTO> emailConfigDTO) {
        List<SubOriginEmailConfigDTO> newConfigs = subOriginService.addEmailConfigList(originId, subOriginId,
                emailConfigDTO);
        return ResponseEntity.ok().body(newConfigs);
    }

    @GetMapping("/{originId}/sub-origin/{subOriginId}/email-configs")
    public ResponseEntity<List<SubOriginEmailConfigDTO>> getSubOriginEmailConfigs(
            @PathVariable("originId") Long originId, @PathVariable("subOriginId") Long subOriginId) {
        List<SubOriginEmailConfigDTO> configs = subOriginService.getSubOriginEmailConfigs(originId, subOriginId);
        return ResponseEntity.ok().body(configs);
    }

    @GetMapping("/support-email/{id}")
    public ResponseEntity<SupportEmailDto> getSupportEmailById(@PathVariable Long id) {
        SupportEmailDto supportEmail = supportEmailService.findById(id);
        return ResponseEntity.ok(supportEmail);
    }

    @GetMapping("/{originId}/support-email")
    public ResponseEntity<List<SupportEmailDto>> getSupportEmailsByOrigin(@PathVariable Long originId) {
        List<SupportEmailDto> supportEmails = supportEmailService.findByOriginId(originId);
        return ResponseEntity.ok(supportEmails);
    }

    @PostMapping("/support-email")
    public ResponseEntity<SupportEmailDto> createSupportEmail(@RequestBody SupportEmailDto request) {
        SupportEmailDto createdSupportEmail = supportEmailService.create(request);
        return ResponseEntity.ok(createdSupportEmail);
    }

    @PutMapping("/support-email")
    public ResponseEntity<SupportEmailDto> updateSupportEmail(
            @RequestBody SupportEmailDto request) {

        SupportEmailDto updatedSupportEmail = supportEmailService.update(request);
        return ResponseEntity.ok(updatedSupportEmail);
    }

    @DeleteMapping("/support-email/{id}")
    public ResponseEntity<Void> deleteSupportEmail(@PathVariable Long id) {
        supportEmailService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
