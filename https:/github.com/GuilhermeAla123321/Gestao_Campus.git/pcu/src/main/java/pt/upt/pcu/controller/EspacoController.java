package pt.upt.pcu.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pt.upt.pcu.model.Espaco;
import pt.upt.pcu.repository.EspacoRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/espacos")
public class EspacoController {

    private final EspacoRepository espacoRepository;

    public EspacoController(EspacoRepository espacoRepository) {
        this.espacoRepository = espacoRepository;
    }

    /** GET /api/espacos — lista todos os espaços */
    @GetMapping
    public List<Espaco> listar() {
        return espacoRepository.findAllByOrderByNome();
    }

    /** GET /api/espacos?tipo=sala|laboratorio */
    @GetMapping(params = "tipo")
    public List<Espaco> listarPorTipo(@RequestParam String tipo) {
        try {
            return espacoRepository.findByTipoOrderByNome(Espaco.TipoEspaco.valueOf(tipo));
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }

    /** POST /api/espacos — criar espaço (admin) */
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> criar(@RequestBody Map<String, Object> body) {
        String nome     = (String) body.get("nome");
        String tipoStr  = (String) body.getOrDefault("tipo", "sala");
        String piso     = (String) body.get("piso");
        String edificio = (String) body.get("edificio");
        int cap         = Integer.parseInt(String.valueOf(body.getOrDefault("capacidade", 0)));
        String equip    = (String) body.getOrDefault("equipamentos", "");

        if (nome == null || piso == null || edificio == null || cap <= 0) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Campos obrigatórios em falta."));
        }

        Espaco e = new Espaco();
        e.setNome(nome);
        e.setTipo(Espaco.TipoEspaco.valueOf(tipoStr));
        e.setPiso(piso);
        e.setEdificio(edificio);
        e.setCapacidade(cap);
        e.setEquipamentos(equip);
        return ResponseEntity.ok(espacoRepository.save(e));
    }

    /** PUT /api/espacos/{id}/estado  — colocar em manutenção ou repor (admin) */
    @PutMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> atualizarEstado(@PathVariable Long id,
                                              @RequestBody Map<String, String> body) {
        return espacoRepository.findById(id).map(e -> {
            try {
                e.setEstado(Espaco.EstadoEspaco.valueOf(body.get("estado")));
                return ResponseEntity.ok(espacoRepository.save(e));
            } catch (IllegalArgumentException ex) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Estado inválido."));
            }
        }).orElse(ResponseEntity.notFound().build());
    }
}
