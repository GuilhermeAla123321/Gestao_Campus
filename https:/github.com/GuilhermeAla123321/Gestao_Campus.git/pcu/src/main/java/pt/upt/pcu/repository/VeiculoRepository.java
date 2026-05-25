package pt.upt.pcu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.upt.pcu.model.Veiculo;

import java.util.List;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {
    List<Veiculo> findByTipoOrderByNumero(Veiculo.TipoVeiculo tipo);
    List<Veiculo> findAllByOrderByTipoAscNumeroAsc();
}
