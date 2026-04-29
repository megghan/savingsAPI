package com.savingsapp.savings.recomendacao;

import com.savingsapp.savings.auth.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints:
 *   POST /recomendacao  → gera recomendação personalizada (com ou sem dívida)
 */
@RestController
@RequestMapping("/recomendacao")
public class RecomendacaoController {

    @Autowired
    private RecomendacaoService recomendacaoService;


    @PostMapping
    public ResponseEntity<RecomendacaoResponseDTO> gerarRecomendacao(
            @AuthenticationPrincipal UserEntity usuario,
            @RequestBody(required = false) RecomendacaoRequestDTO request) {

        try {
            RecomendacaoResponseDTO resposta = recomendacaoService.gerarRecomendacao(usuario, request);
            return ResponseEntity.ok(resposta);

        } catch (IllegalArgumentException e) {
            // Economia mensal zero — usuário gasta mais do que ganha
            return ResponseEntity.badRequest().build();

        } catch (RuntimeException e) {
            // Falha na comunicação com o Gemini
            return ResponseEntity.internalServerError().build();
        }
    }
}
