package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.AuthRequest;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.CreateSessionResponse;
import ec.edu.ucuenca.mspasarelapagos.model.dto.placetoPay.PaymentRequest;
import ec.edu.ucuenca.mspasarelapagos.service.PlaceToPayService;
import jakarta.ws.rs.core.HttpHeaders;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceToPayServiceImpl implements PlaceToPayService {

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

    @Override
    public CreateSessionResponse createSession(PaymentRequest payment,
                                               String returnUrl,
                                               String ipAddress,
                                               String userAgent) {

        var body = new LinkedHashMap<String, Object>();
        body.put("auth", login());
        body.put("payment", payment);
        body.put("returnUrl", returnUrl);
        body.put("ipAddress", ipAddress);
        body.put("userAgent", userAgent);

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
}

