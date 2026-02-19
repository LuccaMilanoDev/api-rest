package lucca_dev.rest_api.controller;

import lombok.RequiredArgsConstructor;
import lucca_dev.rest_api.dto.request.TabelaTarifariaRequest;
import lucca_dev.rest_api.dto.response.TabelaTarifariaResponse;
import lucca_dev.rest_api.service.TabelaTarifariaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tabelas-tarifarias")
@RequiredArgsConstructor
public class TabelaTarifariaController {

    private final TabelaTarifariaService tabelaTarifariaService;

    @PostMapping
    public ResponseEntity<TabelaTarifariaResponse> criar(@RequestBody TabelaTarifariaRequest request) {
        TabelaTarifariaResponse response = tabelaTarifariaService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TabelaTarifariaResponse>> listarTodas() {
        return ResponseEntity.ok(tabelaTarifariaService.listarTodas());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        tabelaTarifariaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
