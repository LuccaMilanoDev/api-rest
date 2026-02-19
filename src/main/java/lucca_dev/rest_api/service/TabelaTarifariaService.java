package lucca_dev.rest_api.service;

import lombok.RequiredArgsConstructor;
import lucca_dev.rest_api.dto.request.CategoriaTarifariaRequest;
import lucca_dev.rest_api.dto.request.FaixaConsumoRequest;
import lucca_dev.rest_api.dto.request.TabelaTarifariaRequest;
import lucca_dev.rest_api.dto.response.CategoriaTarifariaResponse;
import lucca_dev.rest_api.dto.response.FaixaConsumoResponse;
import lucca_dev.rest_api.dto.response.TabelaTarifariaResponse;
import lucca_dev.rest_api.exception.BusinessException;
import lucca_dev.rest_api.exception.ResourceNotFoundException;
import lucca_dev.rest_api.model.CategoriaTarifaria;
import lucca_dev.rest_api.model.FaixaConsumo;
import lucca_dev.rest_api.model.TabelaTarifaria;
import lucca_dev.rest_api.repository.TabelaTarifariaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TabelaTarifariaService {

    private final TabelaTarifariaRepository tabelaTarifariaRepository;

    @Transactional
    public TabelaTarifariaResponse criar(TabelaTarifariaRequest request) {
        validarRequest(request);

        TabelaTarifaria tabela = TabelaTarifaria.builder()
                .nome(request.getNome())
                .dataVigencia(request.getDataVigencia())
                .categorias(new ArrayList<>())
                .build();

        for (CategoriaTarifariaRequest catReq : request.getCategorias()) {
            CategoriaTarifaria categoriaTarifaria = CategoriaTarifaria.builder()
                    .categoria(catReq.getCategoria())
                    .tabelaTarifaria(tabela)
                    .faixas(new ArrayList<>())
                    .build();

            for (FaixaConsumoRequest faixaReq : catReq.getFaixas()) {
                FaixaConsumo faixa = FaixaConsumo.builder()
                        .inicio(faixaReq.getInicio())
                        .fim(faixaReq.getFim())
                        .valorUnitario(faixaReq.getValorUnitario())
                        .categoriaTarifaria(categoriaTarifaria)
                        .build();
                categoriaTarifaria.getFaixas().add(faixa);
            }

            tabela.getCategorias().add(categoriaTarifaria);
        }

        TabelaTarifaria salva = tabelaTarifariaRepository.save(tabela);
        return toResponse(salva);
    }

    @Transactional(readOnly = true)
    public List<TabelaTarifariaResponse> listarTodas() {
        return tabelaTarifariaRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void excluir(Long id) {
        TabelaTarifaria tabela = tabelaTarifariaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tabela tarifária não encontrada com id: " + id));
        tabelaTarifariaRepository.delete(tabela);
    }

    @Transactional(readOnly = true)
    public TabelaTarifaria buscarPorId(Long id) {
        return tabelaTarifariaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tabela tarifária não encontrada com id: " + id));
    }

    private void validarRequest(TabelaTarifariaRequest request) {
        if (request.getNome() == null || request.getNome().isBlank()) {
            throw new BusinessException("O nome da tabela tarifária é obrigatório.");
        }
        if (request.getCategorias() == null || request.getCategorias().isEmpty()) {
            throw new BusinessException("A tabela tarifária deve conter ao menos uma categoria.");
        }
        for (CategoriaTarifariaRequest catReq : request.getCategorias()) {
            if (catReq.getCategoria() == null) {
                throw new BusinessException("A categoria do consumidor é obrigatória.");
            }
            if (catReq.getFaixas() == null || catReq.getFaixas().isEmpty()) {
                throw new BusinessException("A categoria " + catReq.getCategoria() + " deve conter ao menos uma faixa de consumo.");
            }
            validarFaixas(catReq.getCategoria().name(), catReq.getFaixas());
        }
    }

    private void validarFaixas(String categoria, List<FaixaConsumoRequest> faixas) {
        List<FaixaConsumoRequest> ordenadas = faixas.stream()
                .sorted(Comparator.comparingInt(FaixaConsumoRequest::getInicio))
                .toList();

        for (FaixaConsumoRequest faixa : ordenadas) {
            if (faixa.getInicio() == null || faixa.getFim() == null || faixa.getValorUnitario() == null) {
                throw new BusinessException("Categoria " + categoria + ": todos os campos da faixa (inicio, fim, valorUnitario) são obrigatórios.");
            }
            if (faixa.getInicio() >= faixa.getFim()) {
                throw new BusinessException("Categoria " + categoria + ": o início da faixa (" + faixa.getInicio() + ") deve ser menor que o fim (" + faixa.getFim() + ").");
            }
        }

        if (ordenadas.get(0).getInicio() != 0) {
            throw new BusinessException("Categoria " + categoria + ": a primeira faixa deve iniciar em 0 m³.");
        }

        for (int i = 1; i < ordenadas.size(); i++) {
            FaixaConsumoRequest anterior = ordenadas.get(i - 1);
            FaixaConsumoRequest atual = ordenadas.get(i);

            if (atual.getInicio() <= anterior.getFim() && atual.getFim() >= anterior.getInicio()) {
                throw new BusinessException("Categoria " + categoria + ": as faixas não podem ter intervalos sobrepostos. Conflito entre faixa [" +
                        anterior.getInicio() + "-" + anterior.getFim() + "] e [" + atual.getInicio() + "-" + atual.getFim() + "].");
            }

            if (atual.getInicio() != anterior.getFim() + 1) {
                throw new BusinessException("Categoria " + categoria + ": há lacuna entre a faixa [" +
                        anterior.getInicio() + "-" + anterior.getFim() + "] e [" + atual.getInicio() + "-" + atual.getFim() + "]. As faixas devem ser contíguas.");
            }
        }
    }

    private TabelaTarifariaResponse toResponse(TabelaTarifaria tabela) {
        List<CategoriaTarifariaResponse> categoriasResp = tabela.getCategorias().stream()
                .map(cat -> CategoriaTarifariaResponse.builder()
                        .categoria(cat.getCategoria().name())
                        .faixas(cat.getFaixas().stream()
                                .sorted(Comparator.comparingInt(FaixaConsumo::getInicio))
                                .map(f -> FaixaConsumoResponse.builder()
                                        .inicio(f.getInicio())
                                        .fim(f.getFim())
                                        .valorUnitario(f.getValorUnitario())
                                        .build())
                                .toList())
                        .build())
                .toList();

        return TabelaTarifariaResponse.builder()
                .id(tabela.getId())
                .nome(tabela.getNome())
                .dataVigencia(tabela.getDataVigencia())
                .categorias(categoriasResp)
                .build();
    }
}
