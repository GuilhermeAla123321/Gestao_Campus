package pt.upt.pcu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.upt.pcu.model.Espaco;

import java.util.List;

public interface EspacoRepository extends JpaRepository<Espaco, Long> {
    List<Espaco> findByTipoOrderByNome(Espaco.TipoEspaco tipo);
    List<Espaco> findAllByOrderByNome();
}
