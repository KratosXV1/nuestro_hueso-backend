package cl.nuestrohueso.ms_ventas.repository;

import cl.nuestrohueso.ms_ventas.model.Boleta;
import cl.nuestrohueso.ms_ventas.model.EstadoBoleta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    List<Boleta> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
    List<Boleta> findByEstadoOrderByFechaDesc(EstadoBoleta estado);
    List<Boleta> findAllByOrderByFechaDesc();
}