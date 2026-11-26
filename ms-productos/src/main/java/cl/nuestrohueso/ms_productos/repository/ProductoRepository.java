package cl.nuestrohueso.ms_productos.repository;

import cl.nuestrohueso.ms_productos.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    boolean existsByCodigoIgnoreCase(String codigo);
    boolean existsByCategoriaId(Long categoriaId);

    @Query("SELECT p FROM Producto p WHERE " +
            "(:soloActivos = false OR p.activo = true) AND " +
            "(:categoriaId IS NULL OR p.categoria.id = :categoriaId) AND " +
            "(:q IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :q, '%')) " +
            "OR LOWER(p.codigo) LIKE LOWER(CONCAT('%', :q, '%')))")
    List<Producto> buscarFiltrado(@Param("soloActivos") boolean soloActivos,
                                  @Param("categoriaId") Long categoriaId,
                                  @Param("q") String q);

    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.stock <= p.stockCritico")
    List<Producto> findCriticos();
}