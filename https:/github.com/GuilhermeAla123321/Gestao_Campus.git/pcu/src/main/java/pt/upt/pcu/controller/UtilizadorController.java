package pt.upt.pcu.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import pt.upt.pcu.model.Utilizador;
import pt.upt.pcu.repository.UtilizadorRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/utilizadores")
public class UtilizadorController {

    private final UtilizadorRepository utilizadorRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilizadorController(UtilizadorRepository utilizadorRepository,
                                PasswordEncoder passwordEncoder) {
        this.utilizadorRepository = utilizadorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** GET /api/utilizadores — listar todos (admin) */
    @GetMapping
    public List<Utilizador> listar() {
        return utilizadorRepository.findAllByOrderByCreatedAtDesc();
    }

    /** POST /api/utilizadores — criar utilizador (admin) */
    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Map<String, Object> body) {
        String nome     = (String) body.get("nome");
        String apelido  = (String) body.get("apelido");
        String email    = (String) body.get("email");
        String numero   = (String) body.get("numero");
        String tipoStr  = (String) body.getOrDefault("tipo", "estudante");
        String password = (String) body.get("password");

        if (nome == null || apelido == null || email == null || numero == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Campos obrigatórios em falta."));
        }
        if (utilizadorRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Email já registado."));
        }
        if (utilizadorRepository.existsByNumero(numero)) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Número já registado."));
        }

        Utilizador u = new Utilizador();
        u.setNome(nome);
        u.setApelido(apelido);
        u.setEmail(email);
        u.setNumero(numero);
        u.setTipo(Utilizador.TipoUtilizador.valueOf(tipoStr));
        u.setPasswordHash(passwordEncoder.encode(password));

        return ResponseEntity.ok(utilizadorRepository.save(u));
    }

    /** PUT /api/utilizadores/{id}/estado — ativar/desativar (admin) */
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> atualizarEstado(@PathVariable Long id,
                                              @RequestBody Map<String, String> body) {
        return utilizadorRepository.findById(id).map(u -> {
            try {
                u.setEstado(Utilizador.EstadoUtilizador.valueOf(body.get("estado")));
                return ResponseEntity.ok(utilizadorRepository.save(u));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of("erro", "Estado inválido."));
            }
        }).orElse(ResponseEntity.notFound().build());
    }
}
