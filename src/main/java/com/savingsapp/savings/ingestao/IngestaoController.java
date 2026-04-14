package com.savingsapp.savings.ingestao;

import com.savingsapp.savings.auth.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/ingestao")
public class IngestaoController {

    @Autowired
    private IngestaoService service;

    @PostMapping(value= "/csv", consumes = {"multipart/form-data"})
    public ResponseEntity<String> uploadCSV(
            @RequestPart("arquivo") MultipartFile file,
            @AuthenticationPrincipal UserEntity user) {

        try {
            service.processarArquivo(file, user);
            return ResponseEntity.ok("Processamento concluído com sucesso! Suas transações já estão no Savings.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao processar o arquivo: " + e.getMessage());
        }
    }
}