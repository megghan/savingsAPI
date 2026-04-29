package com.savingsapp.savings.inteligencia;

import java.util.List;


public record RelatorioIntelligenceDTO(

        Integer ano,

        Integer mes,

        List<MediaCategoriaDTO> mediasPorCategoria,

        AnomaliaResponseDTO anomalias
) {}
