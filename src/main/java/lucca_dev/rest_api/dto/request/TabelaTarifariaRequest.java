package lucca_dev.rest_api.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TabelaTarifariaRequest {

    private String nome;
    private LocalDate dataVigencia;
    private List<CategoriaTarifariaRequest> categorias;
}
