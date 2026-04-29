package com.savingsapp.savings.inteligencia;

import java.util.List;


public record AnomaliaResponseDTO(

        int totalAnomalias,

        List<AnomaliaDTO> anomalias
) {}
