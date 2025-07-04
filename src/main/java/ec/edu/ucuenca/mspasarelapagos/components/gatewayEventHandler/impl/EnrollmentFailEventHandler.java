package ec.edu.ucuenca.mspasarelapagos.components.gatewayEventHandler.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.boot.jaxb.Origin;
import org.hibernate.mapping.Collection;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.events.Event;

import ec.edu.ucuenca.mspasarelapagos.components.gatewayEventHandler.GatewayEventHandler;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateVirtualKeyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.EventBreakerEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.EventEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailConfigEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;
import ec.edu.ucuenca.mspasarelapagos.model.enums.ProductVirtualKeyTypeEnum;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseConfiguration;
import ec.edu.ucuenca.mspasarelapagos.repository.EventBreakRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.EventRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.SubOriginEmailConfigRepository;
import ec.edu.ucuenca.mspasarelapagos.service.ProductVirtualKeyService;
import ec.edu.ucuenca.mspasarelapagos.service.SendEmailService;
import ec.edu.ucuenca.mspasarelapagos.service.impl.ProductVirtualKeyServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class EnrollmentFailEventHandler implements GatewayEventHandler {

    private final EventRepository eventRepository;
    private final EventBreakRepository eventBreakerRepository;
    private final ProductVirtualKeyService productVirtualKeyService;
    private final SendEmailService sendEmailService;
    private final SubOriginEmailConfigRepository subOriginEmailConfigRepository;

    @Override
    public GatewayEventType getEventType() {
        return GatewayEventType.ENROLLENT_FAIL;
    }

    @Override
    public EventEntity handleEvent(PaymentEntity payment) {

        log.info("Using GatewayEventHandler for event");

        Map<String, Object> key_body = new HashMap<>();
        NovaCourseConfiguration config = (NovaCourseConfiguration) payment.getConfigs().get(0).getConfig();
        OriginEntity origin = payment.getOrigin();

        key_body.put("crn", payment.getProductId());
        key_body.put("termCode", config.termCode);
        key_body.put("levelCode", config.lvlCode);
        key_body.put("configType", config.getConfigType());
        key_body.put("programCode", config.programCode);

        ProductVirtualKeyEntity virtualKey = productVirtualKeyService.getVirtualKey(origin.getIdOrigin(),
                key_body);

        if (virtualKey == null) {

            CreateVirtualKeyDTO creatDTO = CreateVirtualKeyDTO.builder()
                    .keyBody(key_body)
                    .keyType(ProductVirtualKeyTypeEnum.NOVA_COURSE.toString())
                    .originId(origin.getIdOrigin())
                    .includeOriginEmail(false)
                    .build();

            virtualKey = productVirtualKeyService.createVirtualKey(creatDTO);
        }

        EventEntity eventEntity = EventEntity.builder()
                .eventType(GatewayEventType.ENROLLENT_FAIL)
                .cleared(false)
                .order(payment.getPaymentOrder())
                .virtualKey(virtualKey)
                .build();

        eventEntity = eventRepository.save(eventEntity);

        EventBreakerEntity eventBreaker = eventBreakerRepository.saveEventBreaker(eventEntity.getEventType(),
                virtualKey.getIdProductKey(), "usuarioSinAuditoria");

        // When saving the event braker, if the threshold is equal to 3 (the only time
        // the alert should be send), then notify the origin (or suborigin if exists)
        // and a support related email list
        if (eventBreaker.getCurrentCount() != 3) {
            log.info("Notifying break for payments");
            return eventEntity;
        }

        // This whould have like its own handler per config type but because time
        // constrains manual it is for now
        Map<String, Object> productDetail = new HashMap<>();
        productDetail.put("NRC", payment.getProductId());
        productDetail.put("Periodo", config.termCode);
        productDetail.put("Código de nivel", config.lvlCode);
        productDetail.put("Código de programa", config.programCode);

        List<SubOriginEmailConfigEntity> emailConfigs = subOriginEmailConfigRepository
                .findByVirtualKeyId(virtualKey.getIdProductKey());

        if (emailConfigs.size() == 0) {
            // Send email to origin/sub-origin
            sendEmailService.sendEventBreakEmail(
                    Collections.singletonList(origin.getEmail()),
                    origin.getPersonInCharge(),
                    LocalDate.now(),
                    productDetail);

            // Early return to avoid extra steps
            return eventEntity;
        }

        // That 'var' makes me kind of uncomfortable
        for (var emailConfig : emailConfigs) {

            SubOriginEntity subOrigin = emailConfig.getSubOrigin();

            List<String> emails = subOrigin.getEmails().stream()
                    .map(SubOriginEmailEntity::getEmail).toList();

            sendEmailService.sendEventBreakEmail(
                    emails,
                    subOrigin.getName(),
                    LocalDate.now(),
                    productDetail);

        }

        return eventEntity;

    }
}
