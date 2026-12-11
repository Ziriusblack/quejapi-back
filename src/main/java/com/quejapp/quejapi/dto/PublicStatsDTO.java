package com.quejapp.quejapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Cifras agregadas para la home pública. Sin nombres, correos ni datos de quejas. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicStatsDTO {
    private Long totalPqrs;
    private Long closedPqrs;
    private Double averageDaysToResolve;
    private Double satisfactionRate;
}
