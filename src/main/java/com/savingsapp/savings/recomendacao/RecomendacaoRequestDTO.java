package com.savingsapp.savings.recomendacao;

import java.math.BigDecimal;

public record RecomendacaoRequestDTO(


        BigDecimal valorDivida,

        Integer mesesDeDivida
) {}
