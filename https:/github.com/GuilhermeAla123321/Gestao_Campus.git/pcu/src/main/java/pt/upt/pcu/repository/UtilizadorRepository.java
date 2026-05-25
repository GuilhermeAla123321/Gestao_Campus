package pt.upt.pcu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.upt.pcu.model.Utilizador;

import java.util.List;
import java.util.Optional;

public interface UtilizadorRepository extends JpaRepository<Utilizador, Long> {
    Optional<Utilizador> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByNumero(String numero);
    List<Utilizador> findAllByOrderByCreatedAtDesc();
}
