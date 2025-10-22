package ec.edu.ucuenca.mspasarelapagos.components.gatewayEventHandler.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.components.gatewayEventHandler.GatewayEventHandler;
import ec.edu.ucuenca.mspasarelapagos.model.entity.EventBreakerEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.EventEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailConfigEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEmailEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SubOriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.SupportEmailEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.GatewayEventType;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseKeyBody;
import ec.edu.ucuenca.mspasarelapagos.repository.EventBreakRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.EventRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.SubOriginEmailConfigRepository;
import ec.edu.ucuenca.mspasarelapagos.service.SendEmailService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class EnrollmentFailEventHandler implements GatewayEventHandler {

        private final EventRepository eventRepository;
        private final EventBreakRepository eventBreakerRepository;
        // private final ProductVirtualKeyService productVirtualKeyService;
        private final SendEmailService sendEmailService;
        private final SubOriginEmailConfigRepository subOriginEmailConfigRepository;

        @Override
        public GatewayEventType getEventType() {
                return GatewayEventType.ENROLLENT_FAIL;
        }

        @Override
        public EventEntity handleEvent(PaymentEntity payment) {

                log.info("Using EnrollmentFailEventHandler for event");

                // Map<String, Object> key_body = new HashMap<>();
                // NovaCourseConfiguration config = (NovaCourseConfiguration)
                // payment.getConfigs().get(0).getConfig();
                // NovaCourseKeyBody course = (NovaCourseKeyBody)
                // payment.getProduct().getKeyBody();
                OriginEntity origin = payment.getOrigin();

                // key_body.put("crn", course.getCrn());
                // key_body.put("termCode", course.termCode);
                // key_body.put("lvlCode", course.lvlCode);
                // key_body.put("configType", course.getConfigType());
                // key_body.put("programCode", course.programCode);

                // ProductVirtualKeyEntity virtualKey =
                // productVirtualKeyService.getOrCreateVirtualKey(
                // origin.getIdOrigin(),
                // key_body);
                ProductVirtualKeyEntity virtualKey = payment.getProduct();

                // if (virtualKey == null) {

                // CreateVirtualKeyDTO creatDTO = CreateVirtualKeyDTO.builder()
                // .keyBody(key_body)
                // .keyType(ProductVirtualKeyTypeEnum.NOVA_COURSE.toString())
                // .originId(origin.getIdOrigin())
                // .includeOriginEmail(false)
                // .build();

                // virtualKey = productVirtualKeyService.createVirtualKey(creatDTO);
                // }

                EventEntity eventEntity = EventEntity.builder()
                                .eventType(GatewayEventType.ENROLLENT_FAIL)
                                .cleared(false)
                                .payment(payment)
                                .virtualKey(virtualKey)
                                .build();

                DatosSession session = new DatosSession();

                eventEntity.setEstaActivo("S");
                eventEntity.setFechaCreacion(new Date());
                try {
                        eventEntity.setUsuarioCreacion(session.recuperaUsuario());
                } catch (UCuencaException e) {
                        eventEntity.setUsuarioCreacion("usuarioSinAuditoria");
                }

                eventEntity = eventRepository.save(eventEntity);

                String user = "usuarioSinAuditoria";

                try {
                        user = session.recuperaUsuario();
                } catch (UCuencaException e) {
                        user = "usuarioSinAuditoria";
                }

                EventBreakerEntity eventBreaker = eventBreakerRepository.saveEventBreaker(
                                eventEntity.getEventType().toString(),
                                virtualKey.getIdProductKey(), user);

                log.info("Event breaker result: " + eventBreaker.getIdEventBreaker());

                // When saving the event braker, if the threshold is equal to 3 (the only time
                // the alert should be send), then notify the origin (or suborigin if exists)
                // and a support related email list
                if (eventBreaker.getCurrentCount() != 3) {
                        return eventEntity;
                }

                log.info("Notifying break for payments");
                // This whould have like its own handler per config type but because time
                // constrains manual it is for now
                NovaCourseKeyBody course = (NovaCourseKeyBody) virtualKey.getKeyBody();
                Map<String, Object> productDetail = new HashMap<>();
                productDetail.put("NRC", course.getCrn());
                productDetail.put("Periodo", course.getTermCode());
                productDetail.put("Código de nivel", course.getLvlCode());
                productDetail.put("Código de programa", course.getProgramCode());

                List<SubOriginEmailConfigEntity> emailConfigs = subOriginEmailConfigRepository
                                .findByVirtualKeyId(virtualKey.getIdProductKey());

                List<String> emails = payment.getOrigin().getSupportEmails().stream()
                                .map(SupportEmailEntity::getEmail)
                                .collect(Collectors.toCollection(ArrayList::new));

                if (emailConfigs.size() == 0) {
                        emails.add(origin.getEmail());
                        // Send email to origin/sub-origin
                        sendEmailService.sendEventBreakEmail(
                                        emails,
                                        origin.getPersonInCharge(),
                                        LocalDate.now(),
                                        productDetail);

                        // Early return to avoid extra steps
                        return eventEntity;
                }

                // That 'var' makes me kind of uncomfortable
                for (var emailConfig : emailConfigs) {

                        SubOriginEntity subOrigin = emailConfig.getSubOrigin();

                        List<String> sub_emails = subOrigin.getEmails().stream()
                                        .map(SubOriginEmailEntity::getEmail).toList();

                        emails.addAll(sub_emails);

                        sendEmailService.sendEventBreakEmail(
                                        emails,
                                        subOrigin.getName(),
                                        LocalDate.now(),
                                        productDetail);

                }

                return eventEntity;

        }
}
