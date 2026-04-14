package com.savingsapp.savings.ingestao;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;

public record TransactionRequestDTO(
        @CsvBindByName(column = "descricao") String descricao,
        @CsvBindByName(column = "valor") BigDecimal valor,
        @CsvBindByName(column = "data") @CsvDate("yyyy-MM-dd") LocalDate data,
        @CsvBindByName(column = "categoria") String categoria,
        @CsvBindByName(column = "prioridade") Priority prioridade,
        @CsvBindByName(column = "tipo") TransactionType tipo
) {}
