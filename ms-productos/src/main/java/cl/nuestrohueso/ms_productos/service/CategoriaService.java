package cl.nuestrohueso.ms_productos.service;

import cl.nuestrohueso.ms_productos.dto.CategoriaRequest;
import cl.nuestrohueso.ms_productos.dto.CategoriaResponse;
import cl.nuestrohueso.ms_productos.exception.BusinessException;
import cl.nuestrohueso.ms_productos.model.Categoria;
import cl.nuestrohueso.ms_productos.repository.CategoriaRepository;
import cl.nuestrohueso.ms_productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public List<CategoriaResponse> listarTodas() {
        return categoriaRepository.findAll().stream().map(this::toResponse).toList();
    }

    public CategoriaResponse obtenerPorId(Long id) {
        Categoria c = categoriaRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
        return toResponse(c);
    }

    public CategoriaResponse crear(CategoriaRequest req) {
        if (categoriaRepository.existsByNombreIgnoreCase(req.getNombre().trim())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Ya existe una categoría con ese nombre");
        }
        Categoria nueva = Categoria.builder()
                .nombre(req.getNombre().trim())
                .descripcion(req.getDescripcion())
                .build();
        return toResponse(categoriaRepository.save(nueva));
    }

    public CategoriaResponse actualizar(Long id, CategoriaRequest req) {
        Categoria c = categoriaRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));

        String nombreNuevo = req.getNombre().trim();
        if (!c.getNombre().equalsIgnoreCase(nombreNuevo) && categoriaRepository.existsByNombreIgnoreCase(nombreNuevo)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Ya existe otra categoría con ese nombre");
        }

        c.setNombre(nombreNuevo);
        c.setDescripcion(req.getDescripcion());
        return toResponse(categoriaRepository.save(c));
    }

    public void eliminar(Long id) {
        Categoria c = categoriaRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));

        if (productoRepository.existsByCategoriaId(id)) {
            throw new BusinessException(HttpStatus.CONFLICT, "No se puede eliminar una categoría que tiene productos asociados");
        }
        categoriaRepository.delete(c);
    }

    public CategoriaResponse toResponse(Categoria c) {
        return CategoriaResponse.builder()
                .id(c.getId())
                .nombre(c.getNombre())
                .descripcion(c.getDescripcion())
                .build();
    }
}
