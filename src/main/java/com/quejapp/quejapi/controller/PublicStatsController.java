package com.quejapp.quejapi.controller;

import com.quejapp.quejapi.dto.PQRSStatisticsDTO;
import com.quejapp.quejapi.dto.PublicStatsDTO;
import com.quejapp.quejapi.service.PQRSStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicStatsController {

    private final PQRSStatisticsService statisticsService;

    @GetMapping("/stats")
    public ResponseEntity<PublicStatsDTO> getPublicStats() {
        // Reutiliza el cálculo (y la caché) del dashboard, pero expone solo 4 cifras.
        PQRSStatisticsDTO all = statisticsService.getStatistics(null, null);
        return ResponseEntity.ok(PublicStatsDTO.builder()
                .totalPqrs(all.getTotalPqrs())
                .closedPqrs(all.getClosedPqrs())
                .averageDaysToResolve(all.getAverageDaysToResolve())
                .satisfactionRate(all.getSatisfactionRate())
                .build());
    }
}
