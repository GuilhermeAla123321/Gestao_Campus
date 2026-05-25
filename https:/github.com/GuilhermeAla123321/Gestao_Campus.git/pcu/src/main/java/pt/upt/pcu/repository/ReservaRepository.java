package pt.upt.pcu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pt.upt.pcu.model.Reserva;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByUtilizadorIdOrderByDataInicioDesc(Long utilizadorId);

    List<Reserva> findAllByOrderByDataInicioDesc();

    // Verificar conflitos de horário para um espaço
    @Query("SELECT r FROM Reserva r WHERE r.espaco.id = :espacoId " +
           "AND r.estado != 'cancelada' " +
           "AND r.dataInicio < :fim AND r.dataFim > :inicio")
    List<Reserva> findConflitos(@Param("espacoId") Long espacoId,
                                @Param("inicio") LocalDateTime inicio,
                                @Param("fim") LocalDateTime fim);

    // Reservas do mês para relatórios
    @Query("SELECT r FROM Reserva r WHERE MONTH(r.dataInicio) = :mes AND YEAR(r.dataInicio) = :ano " +
           "AND r.estado != 'cancelada' ORDER BY r.dataInicio DESC")
    List<Reserva> findByMesAno(@Param("mes") int mes, @Param("ano") int ano);

    @Query("SELECT COUNT(r) FROM Reserva r WHERE MONTH(r.dataInicio) = :mes AND YEAR(r.dataInicio) = :ano AND r.estado != 'cancelada'")
    long countByMesAno(@Param("mes") int mes, @Param("ano") int ano);
}
