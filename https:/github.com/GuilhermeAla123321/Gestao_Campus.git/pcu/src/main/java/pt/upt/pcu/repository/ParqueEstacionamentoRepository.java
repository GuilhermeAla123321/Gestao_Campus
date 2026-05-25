package pt.upt.pcu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.upt.pcu.model.ParqueEstacionamento;

import java.util.List;

public interface ParqueEstacionamentoRepository extends JpaRepository<ParqueEstacionamento, Long> {
    List<ParqueEstacionamento> findAllByOrderByNome();
}
