package pt.upt.pcu.controller;

import org.springframework.web.bind.annotation.*;
import pt.upt.pcu.model.*;
import pt.upt.pcu.repository.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final EspacoRepository espacoRepository;
    private final VeiculoRepository veiculoRepository;
    private final SensorRepository sensorRepository;
    private final ReservaRepository reservaRepository;
    private final UtilizadorRepository utilizadorRepository;
    private final ParqueEstacionamentoRepository parqueRepository;

    public DashboardController(EspacoRepository espacoRepository,
                               VeiculoRepository veiculoRepository,
                               SensorRepository sensorRepository,
                               ReservaRepository reservaRepository,
                               UtilizadorRepository utilizadorRepository,
                               ParqueEstacionamentoRepository parqueRepository) {
        this.espacoRepository = espacoRepository;
        this.veiculoRepository = veiculoRepository;
        this.sensorRepository = sensorRepository;
        this.reservaRepository = reservaRepository;
        this.utilizadorRepository = utilizadorRepository;
        this.parqueRepository = parqueRepository;
    }

    /** GET /api/dashboard/stats — KPIs para o painel admin */
    @GetMapping("/stats")
    public Map<String, Object> stats() {
        long totalEspacos   = espacoRepository.count();
        long espacosDisp    = espacoRepository.findByTipoOrderByNome(Espaco.TipoEspaco.sala).stream()
            .filter(e -> e.getEstado() == Espaco.EstadoEspaco.disponivel).count()
            + espacoRepository.findByTipoOrderByNome(Espaco.TipoEspaco.laboratorio).stream()
            .filter(e -> e.getEstado() == Espaco.EstadoEspaco.disponivel).count();

        long veiculosDisp   = veiculoRepository.findAllByOrderByTipoAscNumeroAsc().stream()
            .filter(v -> v.getEstado() == Veiculo.EstadoVeiculo.disponivel).count();

        long alertas        = sensorRepository.findByEstado(Sensor.EstadoSensor.alerta).size();

        int mes = LocalDate.now().getMonthValue();
        int ano = LocalDate.now().getYear();
        long reservasMes    = reservaRepository.countByMesAno(mes, ano);

        long totalUsers     = utilizadorRepository.count();

        List<ParqueEstacionamento> parques = parqueRepository.findAllByOrderByNome();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalEspacos",   totalEspacos);
        result.put("espacosDisp",    espacosDisp);
        result.put("veiculosDisp",   veiculosDisp);
        result.put("alertasSensores",alertas);
        result.put("reservasMes",    reservasMes);
        result.put("totalUsers",     totalUsers);
        result.put("parques",        parques);
        return result;
    }

    /** GET /api/dashboard/parques */
    @GetMapping("/parques")
    public List<ParqueEstacionamento> parques() {
        return parqueRepository.findAllByOrderByNome();
    }
}
