package lucca_dev.rest_api.dto.response;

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
public class TabelaTarifariaResponse {

    private Long id;
    private String nome;
    private LocalDate dataVigencia;
    private List<CategoriaTarifariaResponse> categorias;
}
