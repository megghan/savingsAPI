package com.savingsapp.savings.inteligencia;

import java.math.BigDecimal;


public record MediaCategoriaDTO(

        String categoria,

        BigDecimal mediaGastos,

        BigDecimal totalGastos,

        long quantidadeTransacoes
) {}
