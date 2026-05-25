package pt.upt.pcu.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.upt.pcu.model.*;
import pt.upt.pcu.repository.*;

import java.util.*;

@RestController
@RequestMapping("/api/sensores")
public class SensorController {

    private final SensorRepository sensorRepository;
    private final EspacoRepository espacoRepository;

    public SensorController(SensorRepository sensorRepository,
                            EspacoRepository espacoRepository) {
        this.sensorRepository = sensorRepository;
        this.espacoRepository = espacoRepository;
    }

    /** GET /api/sensores — todos os sensores */
    @GetMapping
    public List<Sensor> listar() {
        return sensorRepository.findAllByOrderByCodigoAsc();
    }

    /** GET /api/sensores?tipo=temperatura|energia|qualidade_ar|ocupacao */
    @GetMapping(params = "tipo")
    public List<Sensor> listarPorTipo(@RequestParam String tipo) {
        try {
            return sensorRepository.findByTipoOrderByEstadoDescCodigoAsc(Sensor.TipoSensor.valueOf(tipo));
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }

    /** POST /api/sensores — registar novo sensor (admin) */
    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Map<String, Object> body) {
        String codigo  = (String) body.get("codigo");
        String tipoStr = (String) body.getOrDefault("tipo", "temperatura");
        String unidade = (String) body.getOrDefault("unidade", "");
        Object espacoIdObj = body.get("espacoId");

        if (codigo == null || codigo.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Código obrigatório."));
        }

        Sensor s = new Sensor();
        s.setCodigo(codigo.trim());
        s.setTipo(Sensor.TipoSensor.valueOf(tipoStr));
        s.setUnidade(unidade);

        if (espacoIdObj != null) {
            Long eid = Long.valueOf(String.valueOf(espacoIdObj));
            if (eid > 0) {
                espacoRepository.findById(eid).ifPresent(s::setEspaco);
            }
        }

        return ResponseEntity.ok(sensorRepository.save(s));
    }

    /** DELETE /api/sensores/{id} — remover sensor (admin) */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> remover(@PathVariable Long id) {
        if (!sensorRepository.existsById(id)) return ResponseEntity.notFound().build();
        sensorRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("ok", true));
    }
}
