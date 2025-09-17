package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentOrderCompleteDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.RejectPaymentOrderDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.*;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlaceToPaySessionEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PlaceToPaySessionRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentOrderService;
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
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceToPayServiceImpl implements PlaceToPayService {

    private final PlaceToPaySessionRepository placeToPaySessionRepository;
    private final PaymentOrderRepository paymentOrderRepository;
    private final PaymentOrderService paymentOrderService;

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
                    .baseUrl(baseUrl)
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

    @Transactional
    @Override
    public WaitingConfirmationReviewResponse reviewWaitingConfirmation(boolean dryRun) {
        List<PaymentOrderEntity> waiting = paymentOrderRepository.findByStatus(PaymentOrderStatus.WAITING_CONFIRMATION);

        AtomicInteger approved = new AtomicInteger(0);
        AtomicInteger rejected = new AtomicInteger(0);
        AtomicInteger noAction = new AtomicInteger(0);
        AtomicInteger errors   = new AtomicInteger(0);

        List<WaitingConfirmationItemDto> items = waiting.stream()
                .map(order -> {
                    String prevStatus = order.getPaymentOrderStatus() != null ? order.getPaymentOrderStatus().name() : null;
                    String action = "NONE";
                    String message = "Sin cambios";
                    String p2pStatus = null;

                    try {
                        if (order.getRequestId() == null) {
                            errors.incrementAndGet();
                            message = "Orden sin requestId asociado; no se puede consultar PlaceToPay";
                            log.warn("WAITING CHECK - idPaymentOrder={} publicCode={} prevStatus={} ERROR: {}",
                                    order.getIdPaymentOrder(), order.getPublicCode(), prevStatus, message);

                            return WaitingConfirmationItemDto.builder()
                                    .idPaymentOrder(order.getIdPaymentOrder())
                                    .publicCode(order.getPublicCode())
                                    .requestId(null)
                                    .previousStatus(prevStatus)
                                    .newStatus(order.getPaymentOrderStatus() != null ? order.getPaymentOrderStatus().name() : null)
                                    .p2pStatus(null)
                                    .actionTaken(action)
                                    .message(message)
                                    .build();
                        }

                        QuerySessionResponse response = querySession(order.getRequestId());
                        p2pStatus = response.getStatus() != null ? response.getStatus().getStatus() : null;

                        // Logs de auditoría previos a accionar
                        log.info("WAITING CHECK - idPaymentOrder={} publicCode={} requestId={} prevStatus={} p2pStatus={} dryRun={}",
                                order.getIdPaymentOrder(), order.getPublicCode(), order.getRequestId(), prevStatus, p2pStatus, dryRun);

                        if ("APPROVED".equalsIgnoreCase(p2pStatus)) {
                            if (!dryRun) {
                                paymentOrderService.completePaymentOrder(
                                        PaymentOrderCompleteDto.builder()
                                                .publicCode(order.getPublicCode())
                                                .idPaymentOrder(order.getIdPaymentOrder())
                                                .build()
                                );
                            }
                            action = "COMPLETED";
                            approved.incrementAndGet();
                            message = dryRun ? "Simulado: marcar como COMPLETED" : "Marcado como COMPLETED";
                            log.info("WAITING CHECK - idPaymentOrder={} acción={}", order.getIdPaymentOrder(), action);

                        } else if ("REJECTED".equalsIgnoreCase(p2pStatus)) {
                            if (!dryRun) {
                                paymentOrderService.rejectPaymentOrder(
                                        RejectPaymentOrderDto.builder()
                                                .idPaymentOrder(order.getIdPaymentOrder())
                                                .observation("El pago fue rechazado desde PlaceToPay")
                                                .build()
                                );
                            }
                            action = "REJECTED";
                            rejected.incrementAndGet();
                            message = dryRun ? "Simulado: marcar como REJECTED" : "Marcado como REJECTED";
                            log.info("WAITING CHECK - idPaymentOrder={} acción={}", order.getIdPaymentOrder(), action);

                        } else {
                            noAction.incrementAndGet();
                            message = "Sin acción (estado P2P: " + p2pStatus + ")";
                            log.info("WAITING CHECK - idPaymentOrder={} sin acción (p2pStatus={})", order.getIdPaymentOrder(), p2pStatus);
                        }

                    } catch (Exception e) {
                        errors.incrementAndGet();
                        message = "Error: " + e.getMessage();
                        log.error("WAITING CHECK - idPaymentOrder={} ERROR {}", order.getIdPaymentOrder(), e.getMessage(), e);
                    }

                    // Recargar estado actual por si cambió (en dryRun no cambia)
                    String newStatus = order.getPaymentOrderStatus() != null ? order.getPaymentOrderStatus().name() : null;
                    if (!dryRun && ("COMPLETED".equals(action) || "REJECTED".equals(action))) {
                        // opcional: volver a leer desde repo si deseas el estado final persistido
                        newStatus = paymentOrderRepository.findById(order.getIdPaymentOrder())
                                .map(o -> o.getPaymentOrderStatus() != null ? o.getPaymentOrderStatus().name() : null)
                                .orElse(newStatus);
                    }

                    return WaitingConfirmationItemDto.builder()
                            .idPaymentOrder(order.getIdPaymentOrder())
                            .publicCode(order.getPublicCode())
                            .requestId(order.getRequestId())
                            .previousStatus(prevStatus)
                            .newStatus(newStatus)
                            .p2pStatus(p2pStatus)
                            .actionTaken(action)
                            .message(message)
                            .build();
                })
                .collect(Collectors.toList());

        return WaitingConfirmationReviewResponse.builder()
                .dryRun(dryRun)
                .totalReviewed(items.size())
                .totalApproved(approved.get())
                .totalRejected(rejected.get())
                .totalNoAction(noAction.get())
                .totalErrors(errors.get())
                .items(items)
                .build();
    }

}

