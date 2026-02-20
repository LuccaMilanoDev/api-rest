package lucca_dev.rest_api.service;

import lombok.RequiredArgsConstructor;
import lucca_dev.rest_api.dto.request.CalculoRequest;
import lucca_dev.rest_api.dto.response.CalculoResponse;
import lucca_dev.rest_api.dto.response.FaixaConsumoResponse;
import lucca_dev.rest_api.dto.response.FaixaDetalhamentoResponse;
import lucca_dev.rest_api.exception.BusinessException;
import lucca_dev.rest_api.exception.ResourceNotFoundException;
import lucca_dev.rest_api.model.CategoriaTarifaria;
import lucca_dev.rest_api.model.FaixaConsumo;
import lucca_dev.rest_api.model.enums.CategoriaConsumidor;
import lucca_dev.rest_api.repository.CategoriaTarifariaRepository;
import lucca_dev.rest_api.repository.FaixaConsumoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CalculoService {

    private final CategoriaTarifariaRepository categoriaTarifariaRepository;
    private final FaixaConsumoRepository faixaConsumoRepository;

    @Transactional(readOnly = true)
    public CalculoResponse calcular(Long tabelaId, CalculoRequest request) {
        CategoriaConsumidor categoriaEnum;
        try {
            categoriaEnum = CategoriaConsumidor.valueOf(request.getCategoria().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Categoria inválida: " + request.getCategoria() +
                    ". Valores aceitos: COMERCIAL, INDUSTRIAL, PARTICULAR, PUBLICO.");
        }

        if (request.getConsumo() == null || request.getConsumo() < 0) {
            throw new BusinessException("O consumo deve ser um valor inteiro não negativo.");
        }

        CategoriaTarifaria categoriaTarifaria = categoriaTarifariaRepository
                .findByTabelaTarifariaIdAndCategoria(tabelaId, categoriaEnum)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria " + categoriaEnum + " não encontrada na tabela tarifária id: " + tabelaId));

        List<FaixaConsumo> faixasOrdenadas = faixaConsumoRepository
                .findByCategoriaTarifariaIdOrderByInicioAsc(categoriaTarifaria.getId());

        if (faixasOrdenadas.isEmpty()) {
            throw new BusinessException("Nenhuma faixa de consumo cadastrada para a categoria " + categoriaEnum);
        }

        int consumoRestante = request.getConsumo();
        BigDecimal valorTotal = BigDecimal.ZERO;
        List<FaixaDetalhamentoResponse> detalhamento = new ArrayList<>();

        for (FaixaConsumo faixa : faixasOrdenadas) {
            if (consumoRestante <= 0) break;

            int capacidadeFaixa = faixa.getInicio() == 0
                    ? faixa.getFim()
                    : faixa.getFim() - faixa.getInicio() + 1;

            int m3Cobrados = Math.min(consumoRestante, capacidadeFaixa);
            BigDecimal subtotal = faixa.getValorUnitario()
                    .multiply(BigDecimal.valueOf(m3Cobrados))
                    .setScale(2, RoundingMode.HALF_UP);

            detalhamento.add(FaixaDetalhamentoResponse.builder()
                    .faixa(FaixaConsumoResponse.builder()
                            .inicio(faixa.getInicio())
                            .fim(faixa.getFim())
                            .build())
                    .m3Cobrados(m3Cobrados)
                    .valorUnitario(faixa.getValorUnitario().setScale(2, RoundingMode.HALF_UP))
                    .subtotal(subtotal)
                    .build());

            valorTotal = valorTotal.add(subtotal);
            consumoRestante -= m3Cobrados;
        }

        if (consumoRestante > 0) {
            throw new BusinessException("As faixas cadastradas para a categoria " + categoriaEnum +
                    " não cobrem o consumo informado. Faltam " + consumoRestante + " m³ sem faixa correspondente.");
        }

        return CalculoResponse.builder()
                .categoria(categoriaEnum.name())
                .consumoTotal(request.getConsumo())
                .valorTotal(valorTotal.setScale(2, RoundingMode.HALF_UP))
                .detalhamento(detalhamento)
                .build();
    }
}
