package com.savingsapp.savings.inteligencia;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.savingsapp.savings.auth.UserEntity;

import java.util.List;

@RestController
@RequestMapping("/inteligencia")
public class IntelligenceController {

    @Autowired
    private IntelligenceService intelligenceService;


    @GetMapping("/media-categorias")
    public ResponseEntity<List<MediaCategoriaDTO>> getMediaPorCategoria(
            @AuthenticationPrincipal UserEntity usuario,
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer mes) {

        List<MediaCategoriaDTO> resultado = intelligenceService.calcularMediaPorCategoria(usuario, ano, mes);
        return ResponseEntity.ok(resultado);
    }


    @GetMapping("/anomalias")
    public ResponseEntity<AnomaliaResponseDTO> getAnomalias(
            @AuthenticationPrincipal UserEntity usuario,
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer mes) {

        AnomaliaResponseDTO resultado = intelligenceService.identificarAnomalias(usuario, ano, mes);
        return ResponseEntity.ok(resultado);
    }


    @GetMapping("/relatorio")
    public ResponseEntity<RelatorioIntelligenceDTO> getRelatorioCompleto(
            @AuthenticationPrincipal UserEntity usuario,
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Integer mes) {

        RelatorioIntelligenceDTO relatorio = intelligenceService.gerarRelatorio(usuario, ano, mes);
        return ResponseEntity.ok(relatorio);
    }
}
