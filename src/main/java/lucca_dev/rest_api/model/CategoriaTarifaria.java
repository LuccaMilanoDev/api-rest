package lucca_dev.rest_api.model;

import jakarta.persistence.*;
import lombok.*;
import lucca_dev.rest_api.model.enums.CategoriaConsumidor;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaTarifaria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private CategoriaConsumidor categoria;

    @ManyToOne
    @JoinColumn(name = "tabela_tarifaria_id")
    private TabelaTarifaria tabelaTarifaria;

    @OneToMany(mappedBy = "categoriaTarifaria", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FaixaConsumo> faixas;
}
