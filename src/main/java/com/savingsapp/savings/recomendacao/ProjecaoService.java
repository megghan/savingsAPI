package com.savingsapp.savings.recomendacao;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ProjecaoService {

    private static final BigDecimal CEM    = new BigDecimal("100");
    private static final BigDecimal CEM_PC = new BigDecimal("1.00");
    private static final BigDecimal CIN_PC = new BigDecimal("0.50");
    private static final BigDecimal VIN_PC = new BigDecimal("0.25");

    public ProjecaoQuitacaoDTO calcular(BigDecimal valorDivida, BigDecimal economiaMensalEstimada) {

        if (economiaMensalEstimada == null || economiaMensalEstimada.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Economia mensal deve ser positiva para calcular projeção de quitação."
            );
        }

        BigDecimal parcela100 = economiaMensalEstimada.multiply(CEM_PC).setScale(2, RoundingMode.HALF_UP);
        BigDecimal parcela50  = economiaMensalEstimada.multiply(CIN_PC).setScale(2, RoundingMode.HALF_UP);
        BigDecimal parcela25  = economiaMensalEstimada.multiply(VIN_PC).setScale(2, RoundingMode.HALF_UP);

        return new ProjecaoQuitacaoDTO(
                valorDivida,
                economiaMensalEstimada,
                parcela100, calcularMeses(valorDivida, parcela100),
                parcela50,  calcularMeses(valorDivida, parcela50),
                parcela25,  calcularMeses(valorDivida, parcela25)
        );
    }

    private int calcularMeses(BigDecimal divida, BigDecimal parcela) {
        return divida.divide(parcela, 0, RoundingMode.CEILING).intValue();
    }
}
