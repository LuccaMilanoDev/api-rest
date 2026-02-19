package lucca_dev.rest_api.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FaixaConsumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer inicio;

    private Integer fim;

    private BigDecimal valorUnitario;

    @ManyToOne
    @JoinColumn(name = "categoria_tarifaria_id")
    private CategoriaTarifaria categoriaTarifaria;
}
