package com.savingsapp.savings.inteligencia;

import java.math.BigDecimal;
import java.time.LocalDate;


public record AnomaliaDTO(

        Long transacaoId,

        String descricao,

        String categoria,

        BigDecimal valor,

        BigDecimal mediaDaCategoria,

        /
        BigDecimal percentualAcimaMedia,

        LocalDate data
) {}
