package com.savingsapp.savings.inteligencia;

import com.savingsapp.savings.auth.UserEntity;
import com.savingsapp.savings.ingestao.TransactionEntity;
import com.savingsapp.savings.ingestao.TransactionRepository;
import com.savingsapp.savings.ingestao.TransactionType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class IntelligenceService {

    /** Limiar de anomalia: gastos 20% acima da média da categoria. */
    private static final BigDecimal LIMIAR_ANOMALIA = new BigDecimal("1.20");

    @Autowired
    private TransactionRepository transactionRepository;

    // -------------------------------------------------------------------------
    // Público
    // -------------------------------------------------------------------------

    public List<MediaCategoriaDTO> calcularMediaPorCategoria(UserEntity usuario, Integer ano, Integer mes) {
        List<TransactionEntity> despesas = buscarDespesas(usuario, ano, mes);
        return calcularMedias(despesas);
    }

    public AnomaliaResponseDTO identificarAnomalias(UserEntity usuario, Integer ano, Integer mes) {
        List<TransactionEntity> despesas = buscarDespesas(usuario, ano, mes);
        List<MediaCategoriaDTO> medias = calcularMedias(despesas);
        List<AnomaliaDTO> anomalias = detectarAnomalias(despesas, medias);
        return new AnomaliaResponseDTO(anomalias.size(), anomalias);
    }

    public RelatorioIntelligenceDTO gerarRelatorio(UserEntity usuario, Integer ano, Integer mes) {
        List<TransactionEntity> despesas = buscarDespesas(usuario, ano, mes);
        List<MediaCategoriaDTO> medias = calcularMedias(despesas);
        List<AnomaliaDTO> anomalias = detectarAnomalias(despesas, medias);
        AnomaliaResponseDTO anomaliaResponse = new AnomaliaResponseDTO(anomalias.size(), anomalias);
        return new RelatorioIntelligenceDTO(ano, mes, medias, anomaliaResponse);
    }

    // -------------------------------------------------------------------------
    // Privado
    // -------------------------------------------------------------------------

    /**
     * Busca todas as despesas do usuário, aplicando filtro de período quando informado.
     * Apenas transações do tipo DESPESA entram no cálculo.
     */
    private List<TransactionEntity> buscarDespesas(UserEntity usuario, Integer ano, Integer mes) {
        List<TransactionEntity> todas = transactionRepository.findAll();

        return todas.stream()
                .filter(t -> t.getUser() != null && t.getUser().getId().equals(usuario.getId()))
                .filter(t -> TransactionType.DESPESA.equals(t.getTipo()))
                .filter(t -> ano == null || t.getData().getYear() == ano)
                .filter(t -> mes == null || t.getData().getMonthValue() == mes)
                .collect(Collectors.toList());
    }

    /**
     * Agrupa as despesas por categoria e calcula a média de valor por transação.
     */
    private List<MediaCategoriaDTO> calcularMedias(List<TransactionEntity> despesas) {
        Map<String, List<TransactionEntity>> porCategoria = despesas.stream()
                .collect(Collectors.groupingBy(t ->
                        t.getCategoria() != null ? t.getCategoria() : "Sem Categoria"));

        return porCategoria.entrySet().stream()
                .map(entry -> {
                    String categoria = entry.getKey();
                    List<TransactionEntity> transacoes = entry.getValue();

                    BigDecimal total = transacoes.stream()
                            .map(TransactionEntity::getValor)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal quantidade = new BigDecimal(transacoes.size());
                    BigDecimal media = total.divide(quantidade, 2, RoundingMode.HALF_UP);

                    return new MediaCategoriaDTO(categoria, media, total, transacoes.size());
                })
                .sorted((a, b) -> b.totalGastos().compareTo(a.totalGastos()))
                .collect(Collectors.toList());
    }

    /**
     * Cruza cada despesa com a média da sua categoria.
     * Considera anomalia qualquer gasto >= 20% acima da média.
     */
    private List<AnomaliaDTO> detectarAnomalias(List<TransactionEntity> despesas,
                                                 List<MediaCategoriaDTO> medias) {
        Map<String, BigDecimal> mediaPorCategoria = medias.stream()
                .collect(Collectors.toMap(MediaCategoriaDTO::categoria, MediaCategoriaDTO::mediaGastos));

        return despesas.stream()
                .filter(t -> {
                    String cat = t.getCategoria() != null ? t.getCategoria() : "Sem Categoria";
                    BigDecimal media = mediaPorCategoria.get(cat);
                    if (media == null || media.compareTo(BigDecimal.ZERO) == 0) return false;
                    // anomalia se valor >= media * 1.20
                    return t.getValor().compareTo(media.multiply(LIMIAR_ANOMALIA)) >= 0;
                })
                .map(t -> {
                    String cat = t.getCategoria() != null ? t.getCategoria() : "Sem Categoria";
                    BigDecimal media = mediaPorCategoria.get(cat);

                    // percentual = ((valor / media) - 1) * 100
                    BigDecimal percentual = t.getValor()
                            .divide(media, 4, RoundingMode.HALF_UP)
                            .subtract(BigDecimal.ONE)
                            .multiply(new BigDecimal("100"))
                            .setScale(2, RoundingMode.HALF_UP);

                    return new AnomaliaDTO(
                            t.getId(),
                            t.getDescricao(),
                            cat,
                            t.getValor(),
                            media,
                            percentual,
                            t.getData()
                    );
                })
                .sorted((a, b) -> b.percentualAcimaMedia().compareTo(a.percentualAcimaMedia()))
                .collect(Collectors.toList());
    }
}
