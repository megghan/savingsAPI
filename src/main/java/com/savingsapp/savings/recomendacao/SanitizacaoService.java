package com.savingsapp.savings.recomendacao;

import com.savingsapp.savings.auth.UserEntity;
import com.savingsapp.savings.ingestao.TransactionEntity;
import com.savingsapp.savings.ingestao.TransactionRepository;
import com.savingsapp.savings.ingestao.TransactionType;
import com.savingsapp.savings.inteligencia.IntelligenceService;
import com.savingsapp.savings.inteligencia.MediaCategoriaDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
public class SanitizacaoService {

    /**
     * Categorias consideradas supérfluas para o cálculo de potencial de economia.
     * Ajustar conforme a taxonomia de categorias usada no app.
     */
    private static final Set<String> CATEGORIAS_SUPERFLUAS = Set.of(
            "Lazer", "Streaming", "Delivery", "Jogos",
            "Assinaturas", "Roupas", "Cosméticos", "Tabacaria"
    );

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private IntelligenceService intelligenceService;

    public ContextoFinanceiroAnonimizado sanitizar(UserEntity usuario, RecomendacaoRequestDTO request) {


        String idSessao = UUID.nameUUIDFromBytes(
                (usuario.getId() + usuario.getEmail()).getBytes()
        ).toString();


        BigDecimal rendaAnonimizada = arredondarParaCentena(usuario.getRenda());


        List<TransactionEntity> todasTransacoes = transactionRepository.findAll().stream()
                .filter(t -> t.getUser() != null && t.getUser().getId().equals(usuario.getId()))
                .collect(Collectors.toList());


        BigDecimal totalReceitas = somarPorTipo(todasTransacoes, TransactionType.RECEITA);
        BigDecimal totalDespesas = somarPorTipo(todasTransacoes, TransactionType.DESPESA);
        BigDecimal economiaMensal = totalReceitas.subtract(totalDespesas)
                .max(BigDecimal.ZERO); // não pode ser negativa para projeção

        List<MediaCategoriaDTO> medias = intelligenceService.calcularMediaPorCategoria(usuario, null, null);


        BigDecimal mediaSuperfluos = medias.stream()
                .filter(m -> CATEGORIAS_SUPERFLUAS.stream()
                        .anyMatch(cat -> cat.equalsIgnoreCase(m.categoria())))
                .map(MediaCategoriaDTO::mediaGastos)
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        List<ContextoFinanceiroAnonimizado.ResumoCategoria> resumo = medias.stream()
                .map(m -> new ContextoFinanceiroAnonimizado.ResumoCategoria(
                        m.categoria(),
                        m.mediaGastos()
                ))
                .collect(Collectors.toList());


        BigDecimal valorDivida   = request != null ? request.valorDivida()   : null;
        Integer    mesesDeDivida = request != null ? request.mesesDeDivida() : null;

        return new ContextoFinanceiroAnonimizado(
                idSessao,
                usuario.getPerfil(),
                rendaAnonimizada,
                valorDivida,
                mesesDeDivida,
                mediaSuperfluos,
                resumo,
                economiaMensal
        );
    }

    private BigDecimal arredondarParaCentena(BigDecimal valor) {
        if (valor == null) return BigDecimal.ZERO;
        // Divide por 100, arredonda, multiplica por 100
        return valor.divide(new BigDecimal("100"), 0, RoundingMode.HALF_DOWN)
                .multiply(new BigDecimal("100"));
    }

    private BigDecimal somarPorTipo(List<TransactionEntity> transacoes, TransactionType tipo) {
        return transacoes.stream()
                .filter(t -> tipo.equals(t.getTipo()))
                .map(TransactionEntity::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}