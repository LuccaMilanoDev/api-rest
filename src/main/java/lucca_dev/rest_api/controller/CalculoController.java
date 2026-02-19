package lucca_dev.rest_api.controller;

import lombok.RequiredArgsConstructor;
import lucca_dev.rest_api.dto.request.CalculoRequest;
import lucca_dev.rest_api.dto.response.CalculoResponse;
import lucca_dev.rest_api.service.CalculoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/calculos")
@RequiredArgsConstructor
public class CalculoController {

    private final CalculoService calculoService;

    @PostMapping
    public ResponseEntity<CalculoResponse> calcular(
            @RequestParam Long tabelaId,
            @RequestBody CalculoRequest request) {
        return ResponseEntity.ok(calculoService.calcular(tabelaId, request));
    }
}
