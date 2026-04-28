package com.savingsapp.savings.inteligencia;

import java.util.List;

/**
 * Relatório consolidado retornado pelo endpoint /inteligencia/relatorio,
 * reunindo médias por categoria e anomalias detectadas no período.
 */
public record RelatorioIntelligenceDTO(

        Integer ano,

        Integer mes,

        List<MediaCategoriaDTO> mediasPorCategoria,

        AnomaliaResponseDTO anomalias
) {}
