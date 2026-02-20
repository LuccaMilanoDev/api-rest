package lucca_dev.rest_api.service;

import lucca_dev.rest_api.dto.request.CalculoRequest;
import lucca_dev.rest_api.dto.response.CalculoResponse;
import lucca_dev.rest_api.exception.BusinessException;
import lucca_dev.rest_api.exception.ResourceNotFoundException;
import lucca_dev.rest_api.model.CategoriaTarifaria;
import lucca_dev.rest_api.model.FaixaConsumo;
import lucca_dev.rest_api.model.enums.CategoriaConsumidor;
import lucca_dev.rest_api.repository.CategoriaTarifariaRepository;
import lucca_dev.rest_api.repository.FaixaConsumoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes de Unidade - CalculoService")
class CalculoServiceTest {

    @Mock
    private CategoriaTarifariaRepository categoriaTarifariaRepository;

    @Mock
    private FaixaConsumoRepository faixaConsumoRepository;

    @InjectMocks
    private CalculoService calculoService;

    private CategoriaTarifaria categoriaTarifaria;
    private List<FaixaConsumo> faixasOrdenadas;

    @BeforeEach
    void setUp() {
        // Criando faixas de consumo para teste
        // Faixa 1: 0-10 representa consumos de 1 a 10 m³ (10 unidades)
        FaixaConsumo faixa1 = FaixaConsumo.builder()
                .inicio(0)
                .fim(10)
                .valorUnitario(new BigDecimal("1.00"))
                .build();

        // Faixa 2: 11-20 representa consumos de 11 a 20 m³ (10 unidades)
        FaixaConsumo faixa2 = FaixaConsumo.builder()
                .inicio(11)
                .fim(20)
                .valorUnitario(new BigDecimal("2.00"))
                .build();

        // Faixa 3: 21+ m³
        FaixaConsumo faixa3 = FaixaConsumo.builder()
                .inicio(21)
                .fim(999999)
                .valorUnitario(new BigDecimal("3.00"))
                .build();

        faixasOrdenadas = Arrays.asList(faixa1, faixa2, faixa3);

        // Criando categoria tarifária
        categoriaTarifaria = CategoriaTarifaria.builder()
                .id(10L)
                .categoria(CategoriaConsumidor.COMERCIAL)
                .faixas(faixasOrdenadas)
                .build();
    }

    @Test
    @DisplayName("Deve calcular corretamente com lógica progressiva - Cenário obrigatório: 18 m³")
    void deveCalcularCorretamenteComLogicaProgressiva18m3() {
        // Arrange
        when(categoriaTarifariaRepository.findByTabelaTarifariaIdAndCategoria(1L, CategoriaConsumidor.COMERCIAL))
                .thenReturn(Optional.of(categoriaTarifaria));
        when(faixaConsumoRepository.findByCategoriaTarifariaIdOrderByInicioAsc(10L))
                .thenReturn(faixasOrdenadas);

        CalculoRequest request = CalculoRequest.builder()
                .categoria("COMERCIAL")
                .consumo(18)
                .build();

        // Act
        CalculoResponse response = calculoService.calcular(1L, request);

        // Assert
        assertNotNull(response);
        assertEquals("COMERCIAL", response.getCategoria());
        assertEquals(18, response.getConsumoTotal());
        
        // Validação da lógica progressiva:
        // Primeiros 10 m³ a R$ 1,00 = R$ 10,00
        // Restantes 8 m³ a R$ 2,00 = R$ 16,00
        // Total = R$ 26,00
        assertEquals(new BigDecimal("26.00"), response.getValorTotal());
        
        // Validar detalhamento
        assertEquals(2, response.getDetalhamento().size());
        
        // Primeira faixa (0-10): 10 m³ cobrados
        assertEquals(10, response.getDetalhamento().get(0).getM3Cobrados());
        assertEquals(new BigDecimal("1.00"), response.getDetalhamento().get(0).getValorUnitario());
        assertEquals(new BigDecimal("10.00"), response.getDetalhamento().get(0).getSubtotal());
        
        // Segunda faixa (11-20): 8 m³ cobrados
        assertEquals(8, response.getDetalhamento().get(1).getM3Cobrados());
        assertEquals(new BigDecimal("2.00"), response.getDetalhamento().get(1).getValorUnitario());
        assertEquals(new BigDecimal("16.00"), response.getDetalhamento().get(1).getSubtotal());
    }

    @Test
    @DisplayName("Deve calcular corretamente consumo dentro de uma única faixa")
    void deveCalcularCorretamenteConsumoEmUnicaFaixa() {
        // Arrange
        when(categoriaTarifariaRepository.findByTabelaTarifariaIdAndCategoria(1L, CategoriaConsumidor.COMERCIAL))
                .thenReturn(Optional.of(categoriaTarifaria));
        when(faixaConsumoRepository.findByCategoriaTarifariaIdOrderByInicioAsc(10L))
                .thenReturn(faixasOrdenadas);

        CalculoRequest request = CalculoRequest.builder()
                .categoria("COMERCIAL")
                .consumo(5)
                .build();

        // Act
        CalculoResponse response = calculoService.calcular(1L, request);

        // Assert
        assertEquals(new BigDecimal("5.00"), response.getValorTotal());
        assertEquals(1, response.getDetalhamento().size());
        assertEquals(5, response.getDetalhamento().get(0).getM3Cobrados());
    }

    @Test
    @DisplayName("Deve calcular corretamente consumo atravessando múltiplas faixas")
    void deveCalcularCorretamenteConsumoEmMultiplasFaixas() {
        // Arrange
        when(categoriaTarifariaRepository.findByTabelaTarifariaIdAndCategoria(1L, CategoriaConsumidor.COMERCIAL))
                .thenReturn(Optional.of(categoriaTarifaria));
        when(faixaConsumoRepository.findByCategoriaTarifariaIdOrderByInicioAsc(10L))
                .thenReturn(faixasOrdenadas);

        CalculoRequest request = CalculoRequest.builder()
                .categoria("COMERCIAL")
                .consumo(25)
                .build();

        // Act
        CalculoResponse response = calculoService.calcular(1L, request);

        // Assert
        // Faixa 1 (0-10): 10 m³ × R$ 1,00 = R$ 10,00
        // Faixa 2 (11-20): 10 m³ × R$ 2,00 = R$ 20,00
        // Faixa 3 (21+): 5 m³ × R$ 3,00 = R$ 15,00
        // Total = R$ 45,00
        assertEquals(new BigDecimal("45.00"), response.getValorTotal());
        assertEquals(3, response.getDetalhamento().size());
    }

    @Test
    @DisplayName("Deve calcular corretamente consumo zero")
    void deveCalcularCorretamenteConsumoZero() {
        // Arrange
        when(categoriaTarifariaRepository.findByTabelaTarifariaIdAndCategoria(1L, CategoriaConsumidor.COMERCIAL))
                .thenReturn(Optional.of(categoriaTarifaria));
        when(faixaConsumoRepository.findByCategoriaTarifariaIdOrderByInicioAsc(10L))
                .thenReturn(faixasOrdenadas);

        CalculoRequest request = CalculoRequest.builder()
                .categoria("COMERCIAL")
                .consumo(0)
                .build();

        // Act
        CalculoResponse response = calculoService.calcular(1L, request);

        // Assert
        assertEquals(new BigDecimal("0.00"), response.getValorTotal());
        assertEquals(0, response.getDetalhamento().size());
    }

    @Test
    @DisplayName("Deve lançar exceção quando categoria não existir")
    void deveLancarExcecaoQuandoCategoriaNaoExistir() {
        // Arrange
        when(categoriaTarifariaRepository.findByTabelaTarifariaIdAndCategoria(1L, CategoriaConsumidor.INDUSTRIAL))
                .thenReturn(Optional.empty());

        CalculoRequest request = CalculoRequest.builder()
                .categoria("INDUSTRIAL")
                .consumo(10)
                .build();

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            calculoService.calcular(1L, request);
        });
    }

    @Test
    @DisplayName("Deve lançar exceção quando categoria for inválida")
    void deveLancarExcecaoQuandoCategoriaForInvalida() {
        // Arrange
        CalculoRequest request = CalculoRequest.builder()
                .categoria("INVALIDA")
                .consumo(10)
                .build();

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            calculoService.calcular(1L, request);
        });
        
        assertTrue(exception.getMessage().contains("Categoria inválida"));
    }

    @Test
    @DisplayName("Deve lançar exceção quando consumo for negativo")
    void deveLancarExcecaoQuandoConsumoForNegativo() {
        // Arrange
        CalculoRequest request = CalculoRequest.builder()
                .categoria("COMERCIAL")
                .consumo(-5)
                .build();

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            calculoService.calcular(1L, request);
        });
        
        assertTrue(exception.getMessage().contains("consumo deve ser um valor inteiro não negativo"));
    }

    @Test
    @DisplayName("Deve lançar exceção quando tabela não for encontrada")
    void deveLancarExcecaoQuandoCategoriaNaoEncontradaNaTabela() {
        // Arrange
        when(categoriaTarifariaRepository.findByTabelaTarifariaIdAndCategoria(eq(999L), eq(CategoriaConsumidor.COMERCIAL)))
                .thenReturn(Optional.empty());

        CalculoRequest request = CalculoRequest.builder()
                .categoria("COMERCIAL")
                .consumo(10)
                .build();

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            calculoService.calcular(999L, request);
        });
    }

    @Test
    @DisplayName("Deve garantir que o cálculo não aplica apenas o valor da última faixa")
    void deveGarantirCalculoProgressivoNaoAplicaApenasUltimaFaixa() {
        // Arrange
        when(categoriaTarifariaRepository.findByTabelaTarifariaIdAndCategoria(1L, CategoriaConsumidor.COMERCIAL))
                .thenReturn(Optional.of(categoriaTarifaria));
        when(faixaConsumoRepository.findByCategoriaTarifariaIdOrderByInicioAsc(10L))
                .thenReturn(faixasOrdenadas);

        CalculoRequest request = CalculoRequest.builder()
                .categoria("COMERCIAL")
                .consumo(18)
                .build();

        // Act
        CalculoResponse response = calculoService.calcular(1L, request);

        // Assert
        // Se fosse apenas o valor da última faixa: 18 × R$ 2,00 = R$ 36,00 (ERRADO)
        // Com lógica progressiva correta: (10 × R$ 1,00) + (8 × R$ 2,00) = R$ 26,00 (CORRETO)
        assertNotEquals(new BigDecimal("36.00"), response.getValorTotal(), 
                "O cálculo NÃO deve aplicar apenas o valor da última faixa");
        assertEquals(new BigDecimal("26.00"), response.getValorTotal(),
                "O cálculo deve aplicar soma ponderada de cada faixa");
    }

    @Test
    @DisplayName("Deve lançar exceção quando faixas não cobrem o consumo informado")
    void deveLancarExcecaoQuandoFaixasNaoCobremConsumo() {
        // Arrange - faixas só cobrem até 20 m³
        FaixaConsumo faixa1 = FaixaConsumo.builder()
                .inicio(0).fim(10).valorUnitario(new BigDecimal("1.00")).build();
        FaixaConsumo faixa2 = FaixaConsumo.builder()
                .inicio(11).fim(20).valorUnitario(new BigDecimal("2.00")).build();
        List<FaixaConsumo> faixasLimitadas = Arrays.asList(faixa1, faixa2);

        when(categoriaTarifariaRepository.findByTabelaTarifariaIdAndCategoria(1L, CategoriaConsumidor.COMERCIAL))
                .thenReturn(Optional.of(categoriaTarifaria));
        when(faixaConsumoRepository.findByCategoriaTarifariaIdOrderByInicioAsc(10L))
                .thenReturn(faixasLimitadas);

        CalculoRequest request = CalculoRequest.builder()
                .categoria("COMERCIAL")
                .consumo(25)
                .build();

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            calculoService.calcular(1L, request);
        });

        assertTrue(exception.getMessage().contains("não cobrem o consumo informado"));
    }
}
