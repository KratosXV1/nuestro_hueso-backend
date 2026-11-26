package cl.nuestrohueso.ms_ventas.repository;

import cl.nuestrohueso.ms_ventas.model.DetalleBoleta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, Long> {
}