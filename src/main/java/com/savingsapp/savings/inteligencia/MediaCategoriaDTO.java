package com.savingsapp.savings.inteligencia;

import java.math.BigDecimal;

/**
 * Representa a média de gastos de uma categoria específica
 * calculada sobre todas as transações do usuário no período.
 */
public record MediaCategoriaDTO(

        String categoria,

        BigDecimal mediaGastos,

        BigDecimal totalGastos,

        long quantidadeTransacoes
) {}
