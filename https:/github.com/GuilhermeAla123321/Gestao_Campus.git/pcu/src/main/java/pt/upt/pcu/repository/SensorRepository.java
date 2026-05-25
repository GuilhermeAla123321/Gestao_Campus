package pt.upt.pcu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.upt.pcu.model.Sensor;

import java.util.List;

public interface SensorRepository extends JpaRepository<Sensor, Long> {
    List<Sensor> findByTipoOrderByEstadoDescCodigoAsc(Sensor.TipoSensor tipo);
    List<Sensor> findByEstado(Sensor.EstadoSensor estado);
    List<Sensor> findAllByOrderByCodigoAsc();
}
