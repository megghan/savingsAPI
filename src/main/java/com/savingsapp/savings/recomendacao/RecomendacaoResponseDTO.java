package com.savingsapp.savings.recomendacao;


public record RecomendacaoResponseDTO(

        ProjecaoQuitacaoDTO projecao,

        String recomendacaoIA,

        boolean modoDivida
) {}
