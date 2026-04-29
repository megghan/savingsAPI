package com.savingsapp.savings.recomendacao;

import com.savingsapp.savings.auth.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class RecomendacaoService {

    @Autowired
    private SanitizacaoService sanitizacaoService;

    @Autowired
    private ProjecaoService projecaoService;

    @Autowired
    private GeminiService geminiService;


    public RecomendacaoResponseDTO gerarRecomendacao(UserEntity usuario, RecomendacaoRequestDTO request) {


        ContextoFinanceiroAnonimizado contexto = sanitizacaoService.sanitizar(usuario, request);


        boolean temDivida = contexto.valorDivida() != null
                && contexto.valorDivida().signum() > 0;

        ProjecaoQuitacaoDTO projecao = null;
        if (temDivida) {
            projecao = projecaoService.calcular(
                    contexto.valorDivida(),
                    contexto.economiaMensalEstimada()
            );
        }


        String textoIA = geminiService.gerarRecomendacao(contexto, projecao);


        return new RecomendacaoResponseDTO(projecao, textoIA, temDivida);
    }
}
