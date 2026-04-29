package com.savingsapp.savings.recomendacao;

import java.math.BigDecimal;
import java.util.List;

public record ContextoFinanceiroAnonimizado(


        String idSessao,

        String perfilInvestidor,

        BigDecimal rendaMensalAnonimizada,

        BigDecimal valorDivida,

        Integer mesesDeDivida,

        BigDecimal mediaGastosSuperfluos,

        List<ResumoCategoria> resumoPorCategoria,

        BigDecimal economiaMensalEstimada
) {

    public record ResumoCategoria(String categoria, BigDecimal mediaGastos) {}
}
