package com.savingsapp.savings.ingestao;

import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.savingsapp.savings.auth.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class IngestaoService {

    @Autowired
    private TransactionRepository repository;

    public void processarArquivo(MultipartFile file, UserEntity user) throws Exception {
        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {

            // Configura o OpenCSV para transformar linhas em DTOs automaticamente
            CsvToBean<TransactionRequestDTO> csvToBean = new CsvToBeanBuilder<TransactionRequestDTO>(reader)
                    .withType(TransactionRequestDTO.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();

            List<TransactionRequestDTO> dtos = csvToBean.parse();

            // Converte os DTOs para Entities e salva
            List<TransactionEntity> transacoes = dtos.stream().map(dto -> {
                TransactionEntity entity = new TransactionEntity();
                entity.setDescricao(dto.descricao());
                entity.setValor(dto.valor());
                entity.setData(dto.data());
                entity.setCategoria(dto.categoria());
                entity.setPrioridade(dto.prioridade());
                entity.setTipo(dto.tipo());
                entity.setUser(user); // Aqui a mágica da segurança: o dono da transação
                return entity;
            }).collect(Collectors.toList());

            repository.saveAll(transacoes);
        }
    }
}