package com.savingsapp.savings.recomendacao;

import java.math.BigDecimal;

public record ProjecaoQuitacaoDTO(

        BigDecimal valorDivida,

        BigDecimal economiaMensalEstimada,

        BigDecimal parcelaCenario100,
        int mesesCenario100,

        BigDecimal parcelaCenario50,
        int mesesCenario50,

        BigDecimal parcelaCenario25,
        int mesesCenario25
) {}
