package pt.upt.pcu.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pt.upt.pcu.model.Veiculo;
import pt.upt.pcu.repository.VeiculoRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/veiculos")
public class VeiculoController {

    private final VeiculoRepository veiculoRepository;

    public VeiculoController(VeiculoRepository veiculoRepository) {
        this.veiculoRepository = veiculoRepository;
    }

    /** GET /api/veiculos */
    @GetMapping
    public List<Veiculo> listar() {
        return veiculoRepository.findAllByOrderByTipoAscNumeroAsc();
    }

    /** PUT /api/veiculos/{id}/estado — admin altera estado */
    @PutMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> atualizarEstado(@PathVariable Long id,
                                              @RequestBody Map<String, String> body) {
        return veiculoRepository.findById(id).map(v -> {
            try {
                v.setEstado(Veiculo.EstadoVeiculo.valueOf(body.get("estado")));
                return ResponseEntity.ok(veiculoRepository.save(v));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Estado inválido."));
            }
        }).orElse(ResponseEntity.notFound().build());
    }
}
