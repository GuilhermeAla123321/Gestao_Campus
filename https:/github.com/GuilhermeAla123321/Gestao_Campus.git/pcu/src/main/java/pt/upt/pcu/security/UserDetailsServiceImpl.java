package pt.upt.pcu.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import pt.upt.pcu.model.Utilizador;
import pt.upt.pcu.repository.UtilizadorRepository;

import java.util.List;

/**
 * Liga o Spring Security à tabela utilizadores do MySQL.
 * O username usado é o email.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UtilizadorRepository utilizadorRepository;

    public UserDetailsServiceImpl(UtilizadorRepository utilizadorRepository) {
        this.utilizadorRepository = utilizadorRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilizador u = utilizadorRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("Utilizador não encontrado: " + email));

        if (u.getEstado() == Utilizador.EstadoUtilizador.inativo) {
            throw new UsernameNotFoundException("Conta desativada.");
        }

        return User.builder()
            .username(u.getEmail())
            .password(u.getPasswordHash())
            .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + u.getTipo().name().toUpperCase())))
            .build();
    }
}
