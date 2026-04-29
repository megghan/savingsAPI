package com.savingsapp.savings.recomendacao;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Integração com a Gemini API (Google Generative AI).
 *
 * Responsabilidades:
 *  1. Construir um prompt estruturado e pedagógico a partir do contexto anonimizado.
 *  2. Chamar a API do Gemini via HTTP.
 *  3. Extrair e retornar o texto gerado.
 *
 * IMPORTANTE: Este Service recebe APENAS {@link ContextoFinanceiroAnonimizado}
 * e {@link ProjecaoQuitacaoDTO}. Nunca deve receber UserEntity ou dados com PII.
 *
 * Configuração necessária em application.properties:
 *   gemini.api.key=SUA_CHAVE_AQUI
 *   gemini.api.url=https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent
 */
@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url:https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper  = new ObjectMapper();


    public String gerarRecomendacao(ContextoFinanceiroAnonimizado contexto, ProjecaoQuitacaoDTO projecao) {
        String prompt = contexto.valorDivida() != null
                ? construirPromptComDivida(contexto, projecao)
                : construirPromptSemDivida(contexto);

        return chamarGemini(prompt);
    }


    private String construirPromptComDivida(ContextoFinanceiroAnonimizado ctx, ProjecaoQuitacaoDTO p) {
        String resumoCategorias = formatarResumoCategorias(ctx.resumoPorCategoria());

        return """
                Você é um educador financeiro amigável e empático, especializado em ajudar jovens brasileiros
                a organizarem suas finanças. Sua linguagem é clara, encorajadora e explica sempre o PORQUÊ
                das sugestões — nunca apenas diz "faça isso", mas ensina o raciocínio por trás.

                === DADOS DO USUÁRIO (anonimizados) ===
                - ID de sessão: %s
                - Renda mensal: R$ %.2f
                - Dívida atual: R$ %.2f (há %d meses)
                - Média de gastos supérfluos por mês: R$ %.2f
                - Economia mensal estimada: R$ %.2f

                Gastos por categoria (média mensal):
                %s

                === PROJEÇÃO DE QUITAÇÃO (calculada pelo sistema) ===
                Comprometendo 100%% da economia → R$ %.2f/mês → %d meses para quitar
                Comprometendo  50%% da economia → R$ %.2f/mês → %d meses para quitar
                Comprometendo  25%% da economia → R$ %.2f/mês → %d meses para quitar

                === SUA TAREFA ===
                Com base nesses dados, escreva uma mensagem de recomendação financeira que:
                1. Comece saudando o usuário de forma encorajadora (sem usar nome).
                2. Apresente os 3 cenários de quitação de forma didática, explicando qual é mais
                   equilibrado para manter qualidade de vida enquanto quita a dívida.
                3. Aponte as 2-3 categorias de maior gasto e sugira onde ele pode cortar gastos,
                   explicando o IMPACTO REAL desse corte na quitação (ex: "cortar R$X em Y
                   anteciparia Z meses").
                4. Dê 3 dicas práticas e motivadoras de economia para o cotidiano.
                5. Finalize com uma mensagem de incentivo genuíno.
                Mantenha o tom leve, positivo e educativo. Responda em português brasileiro.
                """.formatted(
                ctx.idSessao(),
                ctx.rendaMensalAnonimizada(),
                ctx.valorDivida(), ctx.mesesDeDivida(),
                ctx.mediaGastosSuperfluos(),
                ctx.economiaMensalEstimada(),
                resumoCategorias,
                p.parcelaCenario100(), p.mesesCenario100(),
                p.parcelaCenario50(),  p.mesesCenario50(),
                p.parcelaCenario25(),  p.mesesCenario25()
        );
    }

    /**
     * Prompt para usuários SEM dívida — foco em investimentos conforme perfil.
     */
    private String construirPromptSemDivida(ContextoFinanceiroAnonimizado ctx) {
        String resumoCategorias = formatarResumoCategorias(ctx.resumoPorCategoria());

        return """
                Você é um educador financeiro amigável e empático, especializado em ajudar jovens brasileiros
                a construírem riqueza de forma consciente. Sua linguagem é clara, motivadora e explica sempre
                o PORQUÊ das sugestões — você ensina, não apenas recomenda.

                === DADOS DO USUÁRIO (anonimizados) ===
                - ID de sessão: %s
                - Perfil de investidor: %s
                - Renda mensal: R$ %.2f
                - Economia mensal estimada: R$ %.2f
                - Média de gastos supérfluos por mês: R$ %.2f

                Gastos por categoria (média mensal):
                %s

                === SUA TAREFA ===
                Este usuário não tem dívidas — está em ótima posição para começar a investir!
                Escreva uma mensagem de recomendação financeira que:
                1. Celebre o fato de não ter dívidas e parabenize o comportamento financeiro.
                2. Com base no perfil "%s", sugira 3 tipos de investimento adequados ao perfil,
                   explicando O QUE É cada um, POR QUE É adequado ao perfil e QUAL RETORNO ESPERAR.
                3. Mostre o poder dos juros compostos: quanto R$ %.2f/mês investidos renderiam
                   em 1, 5 e 10 anos (use estimativas conservadoras de 0,8%%/mês para CDI).
                4. Aponte os 2 maiores gastos e sugira um pequeno ajuste para aumentar o aporte,
                   explicando o impacto a longo prazo.
                5. Finalize com uma mensagem de incentivo à consistência — que é mais importante
                   que o valor investido.
                Mantenha o tom entusiasta, didático e acessível. Responda em português brasileiro.
                """.formatted(
                ctx.idSessao(),
                ctx.perfilInvestidor(),
                ctx.rendaMensalAnonimizada(),
                ctx.economiaMensalEstimada(),
                ctx.mediaGastosSuperfluos(),
                resumoCategorias,
                ctx.perfilInvestidor(),
                ctx.economiaMensalEstimada()
        );
    }

    private String formatarResumoCategorias(List<ContextoFinanceiroAnonimizado.ResumoCategoria> categorias) {
        if (categorias == null || categorias.isEmpty()) return "  (sem dados de categoria disponíveis)";
        return categorias.stream()
                .map(c -> "  - %s: R$ %.2f/mês".formatted(c.categoria(), c.mediaGastos()))
                .collect(Collectors.joining("\n"));
    }


    private String chamarGemini(String prompt) {
        String url = apiUrl + "?key=" + apiKey;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);


        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                ),
                "generationConfig", Map.of(
                        "temperature",     0.7,
                        "maxOutputTokens", 1024,
                        "topP",            0.9
                )
        );

        try {
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            return extrairTextoResposta(response.getBody());

        } catch (Exception e) {

            throw new RuntimeException("Erro ao comunicar com o Gemini: " + e.getMessage(), e);
        }
    }


    private String extrairTextoResposta(String responseBody) {
        try {
            JsonNode root     = objectMapper.readTree(responseBody);
            JsonNode textNode = root
                    .path("candidates").get(0)
                    .path("content")
                    .path("parts").get(0)
                    .path("text");

            if (textNode.isMissingNode()) {
                throw new RuntimeException("Estrutura inesperada na resposta do Gemini.");
            }
            return textNode.asText();

        } catch (Exception e) {
            throw new RuntimeException("Falha ao parsear resposta do Gemini: " + e.getMessage(), e);
        }
    }
}
