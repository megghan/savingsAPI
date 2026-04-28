package com.savingsapp.savings.inteligencia;

import java.util.List;

/**
 * Envelope de resposta para o endpoint de anomalias,
 * trazendo o total detectado e a lista detalhada.
 */
public record AnomaliaResponseDTO(

        int totalAnomalias,

        List<AnomaliaDTO> anomalias
) {}
