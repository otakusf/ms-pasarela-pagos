package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.BannerCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.StudentInfoDTO;
import lombok.RequiredArgsConstructor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Class service implement for bank account
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class AsyncCallerService {
    @Value("${ethosToken}")
    private String ethosToken;

    private final BannerCom bannerCom;

    @Async
    public CompletableFuture<StudentInfoDTO> fetchNovaStudentInfo(String identification) {
        try {

            String bannerToken = bannerCom.getToken("Authorization " + ethosToken);

            Map<String, String> criteriaMap = new HashMap<>();
            criteriaMap.put("ci_desc", identification);

            // Convert the map to a JSON string
            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writeValueAsString(criteriaMap);

            // URL-encode the JSON
            String criteria = URLEncoder.encode(json, StandardCharsets.UTF_8);

            var info = bannerCom.getInformacionEstudiante(criteria, "bearer " + bannerToken,
                    "application/vnd.hedtech.integration.v1.0.0+json", "application/json;charset=utf-8");

            return CompletableFuture.completedFuture(info.get(0));
        } catch (Exception e) {
            // If the request fails, return an empty string
            return CompletableFuture.completedFuture(null);
        }
    }

    @Async
    public CompletableFuture<Map<String, String>> fetchProgramDescriptions() {
        try {

            String bannerToken = bannerCom.getToken("Authorization " + ethosToken);

            var info = bannerCom.getAllPrograms("bearer " + bannerToken,
                    "application/vnd.hedtech.integration.v1.0.0+json", "application/json;charset=utf-8");

            Map<String, String> programMapping = new HashMap<>();

            info.stream().forEach((program) -> {
                programMapping.put(program.getCodPrograma(), program.getDescPrograma());
            });

            return CompletableFuture.completedFuture(programMapping);
        } catch (Exception e) {
            // If the request fails, return an empty string
            return CompletableFuture.completedFuture(null);
        }
    }
}
