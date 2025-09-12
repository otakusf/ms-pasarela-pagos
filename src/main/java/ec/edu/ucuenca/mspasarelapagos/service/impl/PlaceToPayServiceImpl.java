package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.AuthRequest;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.CreateSessionResponse;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.PaymentRequest;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.QuerySessionResponse;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlaceToPaySessionEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PlaceToPaySessionRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PlaceToPayService;
import jakarta.ws.rs.core.HttpHeaders;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceToPayServiceImpl implements PlaceToPayService {

    private final PlaceToPaySessionRepository placeToPaySessionRepository;
    private final PaymentOrderRepository paymentOrderRepository;

    @Value("${placeToPay.login}")
    private String login;

    @Value("${placeToPay.secretKey}")
    private String secretKey;

    @Value("${placeToPay.url}")
    private String baseUrl;

    @Override
    public AuthRequest login() {
        try {
            String seed = OffsetDateTime.now(ZoneId.of("America/Guayaquil")).toString();
            byte[] rawNonce = UUID.randomUUID().toString().getBytes(StandardCharsets.UTF_8);
            String nonceB64 = Base64.getEncoder().encodeToString(rawNonce);

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(rawNonce);
            md.update(seed.getBytes(StandardCharsets.UTF_8));
            md.update(secretKey.getBytes(StandardCharsets.UTF_8));
            String tranKey = Base64.getEncoder().encodeToString(md.digest());

            return AuthRequest.builder()
                    .login(login)
                    .tranKey(tranKey)
                    .nonce(nonceB64)
                    .seed(seed)
                    .build();

        } catch (Exception e) {
            log.error("Error generando auth", e);
            throw new RuntimeException("No se pudo generar auth para PlaceToPay", e);
        }
    }

    @Transactional
    @Override
    public CreateSessionResponse createSession(PaymentRequest payment,
                                               String returnUrl,
                                               String ipAddress,
                                               String userAgent,
                                               Long idPaymentOrder) {

        var body = new LinkedHashMap<String, Object>();
        body.put("auth", login());
        body.put("payment", payment);
        body.put("returnUrl", returnUrl);
        body.put("ipAddress", ipAddress);
        body.put("userAgent", userAgent);
        final ZoneId zone = ZoneId.of("America/Guayaquil"); // -05:00 sin DST
        String expiration = OffsetDateTime.now(zone)
                .plusMinutes(10)
                .truncatedTo(ChronoUnit.SECONDS)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        body.put("expiration", expiration);

        try {
            WebClient client = WebClient.builder()
                    .baseUrl(baseUrl)
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .build();

            CreateSessionResponse resp = client.post()
                    .uri("/api/session")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(CreateSessionResponse.class)
                    .block();

            if (resp == null || resp.getProcessUrl() == null) {
                throw new IllegalStateException("PlaceToPay no devolvió processUrl");
            }

            log.info("P2P session creada: requestId={}, processUrl={}",
                    resp.getRequestId(), resp.getProcessUrl());

            placeToPaySessionRepository.findByRequestId(resp.getRequestId())
                    .ifPresentOrElse(existing -> {
                        if (!payment.getReference().equals(existing.getReferenceCode())) {
                            throw new IllegalStateException(
                                    "Existe una sesión con el mismo requestId pero distinto referenceCode");
                        }
                    }, () -> {
                        PlaceToPaySessionEntity entity = new PlaceToPaySessionEntity();
                        entity.setRequestId(resp.getRequestId());
                        entity.setReferenceCode(payment.getReference());
                        placeToPaySessionRepository.save(entity);
                    });

            PaymentOrderEntity paymentOrder = paymentOrderRepository.findById(idPaymentOrder)
                    .orElseThrow(() -> new IllegalStateException("No se encontró PaymentOrder con id: " + idPaymentOrder));
            paymentOrder.setRequestId(resp.getRequestId());
            paymentOrderRepository.save(paymentOrder);

            return resp;

        } catch (WebClientResponseException ex) {
            log.error("Error HTTP PlaceToPay: status={} body={}",
                    ex.getStatusCode(), ex.getResponseBodyAsString());
            throw new RuntimeException("Fallo al crear sesión en PlaceToPay: " + ex.getStatusCode(), ex);
        } catch (Exception e) {
            log.error("Error creando sesión en PlaceToPay", e);
            throw new RuntimeException("Error creando sesión en PlaceToPay", e);
        }
    }

    @Override
    public QuerySessionResponse querySession(Long requestId) {
        try {
            WebClient client = WebClient.builder()
                    .baseUrl(baseUrl) // p.ej. https://checkout-test.placetopay.com
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .build();

            var body = new LinkedHashMap<String, Object>();
            body.put("auth", login());

            QuerySessionResponse resp = client.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/session/{requestId}")
                            .build(requestId))
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(QuerySessionResponse.class)
                    .block();

            if (resp == null || resp.getStatus() == null) {
                throw new IllegalStateException("Consulta de sesión sin status");
            }

            log.info("P2P session consultada: requestId={} status={}",
                    resp.getRequestId(), resp.getStatus().getStatus());

            return resp;

        } catch (WebClientResponseException ex) {
            log.error("Error HTTP PlaceToPay (query): status={} body={}",
                    ex.getStatusCode(), ex.getResponseBodyAsString());
            throw new RuntimeException("Fallo al consultar sesión en PlaceToPay: " + ex.getStatusCode(), ex);
        } catch (Exception e) {
            log.error("Error consultando sesión en PlaceToPay", e);
            throw new RuntimeException("Error consultando sesión en PlaceToPay", e);
        }
    }

    @Override
    public boolean isValidSession(Long requestId, String referenceCode) {
        return placeToPaySessionRepository.existsByRequestIdAndReferenceCode(requestId, referenceCode);
    }

}

