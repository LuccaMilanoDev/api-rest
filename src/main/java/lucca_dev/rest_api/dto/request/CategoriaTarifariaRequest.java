package lucca_dev.rest_api.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lucca_dev.rest_api.model.enums.CategoriaConsumidor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaTarifariaRequest {

    private CategoriaConsumidor categoria;
    private List<FaixaConsumoRequest> faixas;
}
