package pt.upt.pcu.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;

    public SecurityConfig(UserDetailsServiceImpl userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Bean exposto para injeção no AuthController.
     * Spring Security 6+ não guarda o contexto automaticamente —
     * o AuthController tem de chamar saveContext() explicitamente.
     */
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // CSRF desativado para API REST (frontend usa fetch com JSON)
            .csrf(csrf -> csrf.disable())

            // Sessões HTTP geridas pelo servidor
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))

            // Usar o repositório de sessão configurado acima
            .securityContext(sc ->
                sc.securityContextRepository(securityContextRepository()))

            // Regras de autorização
            .authorizeHttpRequests(auth -> auth
                // Recursos estáticos e página de login — público
                .requestMatchers("/", "/index.html", "/login.html",
                                 "/css/**", "/js/**", "/img/**").permitAll()
                // Endpoint de login — público
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                // Endpoints exclusivos de admin (base path + sub-paths)
                .requestMatchers("/api/utilizadores", "/api/utilizadores/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/api/sensores", "/api/sensores/**").hasRole("ADMINISTRADOR")
                // /dashboard/stats é admin; /dashboard/parques é para todos autenticados
                .requestMatchers("/api/dashboard/stats").hasRole("ADMINISTRADOR")
                .requestMatchers("/api/dashboard/parques").authenticated()
                // Tudo o resto requer autenticação
                .anyRequest().authenticated()
            )

            // Retornar JSON em vez de redirecionar (é uma API REST)
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, e) -> {
                    res.setStatus(401);
                    res.setContentType("application/json;charset=UTF-8");
                    res.getWriter().write("{\"erro\":\"Não autenticado\"}");
                })
                .accessDeniedHandler((req, res, e) -> {
                    res.setStatus(403);
                    res.setContentType("application/json;charset=UTF-8");
                    res.getWriter().write("{\"erro\":\"Acesso negado\"}");
                })
            );

        return http.build();
    }
}
