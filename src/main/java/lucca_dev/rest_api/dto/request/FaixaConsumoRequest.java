package lucca_dev.rest_api.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FaixaConsumoRequest {

    private Integer inicio;
    private Integer fim;
    private BigDecimal valorUnitario;
}
