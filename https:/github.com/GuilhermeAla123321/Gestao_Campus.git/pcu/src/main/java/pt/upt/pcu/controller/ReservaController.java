package pt.upt.pcu.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pt.upt.pcu.model.*;
import pt.upt.pcu.repository.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaRepository reservaRepository;
    private final EspacoRepository espacoRepository;
    private final UtilizadorRepository utilizadorRepository;

    public ReservaController(ReservaRepository reservaRepository,
                             EspacoRepository espacoRepository,
                             UtilizadorRepository utilizadorRepository) {
        this.reservaRepository = reservaRepository;
        this.espacoRepository = espacoRepository;
        this.utilizadorRepository = utilizadorRepository;
    }

    /** GET /api/reservas — admin vê todas, utilizador vê as suas */
    @GetMapping
    public List<Map<String, Object>> listar(Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));

        List<Reserva> lista;
        if (isAdmin) {
            lista = reservaRepository.findAllByOrderByDataInicioDesc();
        } else {
            Utilizador u = utilizadorRepository.findByEmail(auth.getName()).orElseThrow();
            lista = reservaRepository.findByUtilizadorIdOrderByDataInicioDesc(u.getId());
        }
        return lista.stream().map(this::toMap).toList();
    }

    /** POST /api/reservas — criar reserva */
    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Map<String, Object> body, Authentication auth) {
        Long espacoId = Long.valueOf(String.valueOf(body.get("espacoId")));
        String inicioStr = (String) body.get("dataInicio");
        String fimStr    = (String) body.get("dataFim");

        if (espacoId == null || inicioStr == null || fimStr == null) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Campos obrigatórios em falta."));
        }

        LocalDateTime inicio = parseDateTime(inicioStr);
        LocalDateTime fim    = parseDateTime(fimStr);

        if (!fim.isAfter(inicio)) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Data/hora de fim deve ser posterior ao início."));
        }

        // Verificar conflitos
        List<Reserva> conflitos = reservaRepository.findConflitos(espacoId, inicio, fim);
        if (!conflitos.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Espaço já reservado nesse horário."));
        }

        Espaco espaco = espacoRepository.findById(espacoId)
            .orElseThrow(() -> new RuntimeException("Espaço não encontrado"));

        if (espaco.getEstado() == Espaco.EstadoEspaco.manutencao) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Espaço em manutenção."));
        }

        Utilizador u = utilizadorRepository.findByEmail(auth.getName()).orElseThrow();

        Reserva r = new Reserva();
        r.setUtilizador(u);
        r.setEspaco(espaco);
        r.setDataInicio(inicio);
        r.setDataFim(fim);
        r.setEstado(Reserva.EstadoReserva.confirmada);

        // Marcar espaço como ocupado se a reserva for agora
        LocalDateTime agora = LocalDateTime.now();
        if (inicio.isBefore(agora) && fim.isAfter(agora)) {
            espaco.setEstado(Espaco.EstadoEspaco.ocupado);
            espacoRepository.save(espaco);
        }

        return ResponseEntity.ok(toMap(reservaRepository.save(r)));
    }

    /** DELETE /api/reservas/{id} — cancelar reserva */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelar(@PathVariable Long id, Authentication auth) {
        return reservaRepository.findById(id).map(r -> {
            boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));
            boolean isOwner = r.getUtilizador().getEmail().equals(auth.getName());

            if (!isAdmin && !isOwner) {
                return ResponseEntity.status(403).body(Map.of("erro", "Sem permissão."));
            }
            r.setEstado(Reserva.EstadoReserva.cancelada);
            return ResponseEntity.ok(toMap(reservaRepository.save(r)));
        }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * Aceita tanto "2026-05-22T14:30" (sem segundos, vindo do datetime-local)
     * como "2026-05-22T14:30:00" (com segundos).
     */
    private static LocalDateTime parseDateTime(String s) {
        if (s == null) throw new IllegalArgumentException("Data/hora nula.");
        if (s.length() == 16) s = s + ":00"; // acrescentar segundos se necessário
        return LocalDateTime.parse(s);
    }

    private Map<String, Object> toMap(Reserva r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id",           r.getId());
        m.put("utilizador",   r.getUtilizador().getNome() + " " + r.getUtilizador().getApelido());
        m.put("espaco",       r.getEspaco().getNome());
        m.put("espacoId",     r.getEspaco().getId());
        m.put("dataInicio",   r.getDataInicio().toString());
        m.put("dataFim",      r.getDataFim().toString());
        m.put("estado",       r.getEstado().name());
        return m;
    }
}
