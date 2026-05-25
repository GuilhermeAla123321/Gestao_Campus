package pt.upt.pcu.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import pt.upt.pcu.model.Utilizador;
import pt.upt.pcu.repository.UtilizadorRepository;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UtilizadorRepository utilizadorRepository;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          UtilizadorRepository utilizadorRepository,
                          SecurityContextRepository securityContextRepository) {
        this.authenticationManager = authenticationManager;
        this.utilizadorRepository = utilizadorRepository;
        this.securityContextRepository = securityContextRepository;
    }

    /**
     * POST /api/auth/login
     * Corpo: { "email": "...", "password": "..." }
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        String email    = body.getOrDefault("email", "").trim();
        String password = body.getOrDefault("password", "");

        try {
            Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password));

            // Spring Security 6+: guardar contexto explicitamente na sessão HTTP
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, request, response);

            // Atualizar último acesso
            utilizadorRepository.findByEmail(email).ifPresent(u -> {
                u.setUltimoAcesso(LocalDateTime.now());
                utilizadorRepository.save(u);
            });

            Utilizador u = utilizadorRepository.findByEmail(email).orElseThrow();
            return ResponseEntity.ok(Map.of(
                "id",      u.getId(),
                "nome",    u.getNome(),
                "apelido", u.getApelido(),
                "email",   u.getEmail(),
                "tipo",    u.getTipo().name()
            ));

        } catch (BadCredentialsException | DisabledException | UsernameNotFoundException e) {
            return ResponseEntity.status(401)
                .body(Map.of("erro", "Email ou password incorretos."));
        }
    }

    /**
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of("ok", true));
    }

    /**
     * GET /api/auth/me — devolve o utilizador da sessão atual
     */
    @GetMapping("/me")
    public ResponseEntity<?> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || "anonymousUser".equals(auth.getPrincipal())) {
            return ResponseEntity.status(401).body(Map.of("erro", "Não autenticado"));
        }
        return utilizadorRepository.findByEmail(auth.getName())
            .map(u -> ResponseEntity.ok(Map.of(
                "id",      u.getId(),
                "nome",    u.getNome(),
                "apelido", u.getApelido(),
                "email",   u.getEmail(),
                "tipo",    u.getTipo().name()
            )))
            .orElse(ResponseEntity.status(404).build());
    }
}
