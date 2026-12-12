package com.quejapp.quejapi.service;

import com.quejapp.quejapi.dto.NeuralPriorityRequestDTO;
import com.quejapp.quejapi.dto.NeuralPriorityResponseDTO;
import com.quejapp.quejapi.model.Complaint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class NeuralPriorityService {

    @Value("${nn.service.url:http://127.0.0.1:8000}")
    private String nnServiceUrl;

    /** Clave compartida con el servicio de IA (cabecera X-API-Key). Vacía = no se envía. */
    @Value("${nn.service.api-key:}")
    private String apiKey;

    private final RestTemplate restTemplate;

    public NeuralPriorityService(@Value("${nn.service.timeout-ms:10000}") int readTimeoutMs) {
        // Sin timeouts, un servicio de IA dormido (cold start) dejaba colgada la creación de la queja.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(readTimeoutMs);
        this.restTemplate = new RestTemplate(factory);
    }

    public NeuralPriorityResponseDTO predictPriority(NeuralPriorityRequestDTO request) {
        try {
            String baseUrl = nnServiceUrl.replaceAll("/+$", "");
            String endpoint = baseUrl + "/predict-priority";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (apiKey != null && !apiKey.isBlank()) {
                headers.set("X-API-Key", apiKey);
            }

            HttpEntity<NeuralPriorityRequestDTO> entity = new HttpEntity<>(request, headers);

            ResponseEntity<NeuralPriorityResponseDTO> response = restTemplate.postForEntity(
                    endpoint,
                    entity,
                    NeuralPriorityResponseDTO.class
            );

            NeuralPriorityResponseDTO body = response.getBody();
            return body != null ? body : fallback();
        } catch (Exception e) {
            // Una confianza de 0.0 significa "no hubo predicción": la queja se guarda igual.
            log.warn("Servicio de IA no disponible ({}): {}. Se usa prioridad MEDIA sin confianza.",
                    nnServiceUrl, e.getMessage());
            return fallback();
        }
    }

    private NeuralPriorityResponseDTO fallback() {
        return new NeuralPriorityResponseDTO(
                "MEDIA",
                0.0,
                Map.of("BAJA", 0.0, "MEDIA", 0.0, "ALTA", 0.0)
        );
    }

    public NeuralPriorityResponseDTO predictFromComplaint(Complaint complaint, int past30dTickets) {
        NeuralPriorityRequestDTO dto = NeuralPriorityRequestDTO.builder()
                .type(complaint.getType() != null ? complaint.getType() : 0)
                .category(complaint.getCategory() != null ? complaint.getCategory() : 0)
                .department(complaint.getDepartment() != null ? complaint.getDepartment() : "Gerencia")
                .subject(complaint.getSubject() != null ? complaint.getSubject() : "")
                .description(complaint.getDescription() != null ? complaint.getDescription() : "")
                .recievedDate(complaint.getRecievedDate() != null ? complaint.getRecievedDate().toString() : null)
                .past30dTickets(past30dTickets)
                .build();

        return predictPriority(dto);
    }
}