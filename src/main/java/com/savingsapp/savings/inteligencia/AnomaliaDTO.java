package com.savingsapp.savings.inteligencia;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa uma transação identificada como anomalia,
 * ou seja, com valor >= 20% acima da média da sua categoria.
 */
public record AnomaliaDTO(

        Long transacaoId,

        String descricao,

        String categoria,

        BigDecimal valor,

        BigDecimal mediaDaCategoria,

        /** Percentual acima da média. Ex: 35.5 significa 35,5% acima. */
        BigDecimal percentualAcimaMedia,

        LocalDate data
) {}
