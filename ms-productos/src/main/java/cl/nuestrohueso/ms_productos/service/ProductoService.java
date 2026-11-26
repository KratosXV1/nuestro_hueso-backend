package cl.nuestrohueso.ms_productos.service;

import cl.nuestrohueso.ms_productos.dto.ProductoRequest;
import cl.nuestrohueso.ms_productos.dto.ProductoResponse;
import cl.nuestrohueso.ms_productos.exception.BusinessException;
import cl.nuestrohueso.ms_productos.model.Categoria;
import cl.nuestrohueso.ms_productos.model.Producto;
import cl.nuestrohueso.ms_productos.repository.CategoriaRepository;
import cl.nuestrohueso.ms_productos.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final CategoriaService categoriaService;

    public List<ProductoResponse> listar(Long categoriaId, String q, boolean incluirInactivos) {
        boolean soloActivos = !incluirInactivos;
        String filtroTexto = (q != null && !q.isBlank()) ? q.trim() : null;
        return productoRepository.buscarFiltrado(soloActivos, categoriaId, filtroTexto)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ProductoResponse> listarCriticos() {
        return productoRepository.findCriticos()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ProductoResponse obtenerPorId(Long id) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        return toResponse(p);
    }

    public ProductoResponse crear(ProductoRequest req) {
        if (productoRepository.existsByCodigoIgnoreCase(req.getCodigo().trim())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Ya existe un producto con ese código");
        }
        Categoria cat = categoriaRepository.findById(req.getCategoriaId())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));

        Producto nuevo = Producto.builder()
                .codigo(req.getCodigo().trim().toUpperCase())
                .nombre(req.getNombre().trim())
                .descripcion(req.getDescripcion())
                .precio(req.getPrecio())
                .stock(req.getStock())
                .stockCritico(req.getStockCritico())
                .imagenUrl(req.getImagenUrl())
                .activo(true)
                .categoria(cat)
                .build();

        return toResponse(productoRepository.save(nuevo));
    }

    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        String codigoNuevo = req.getCodigo().trim().toUpperCase();
        if (!p.getCodigo().equalsIgnoreCase(codigoNuevo) && productoRepository.existsByCodigoIgnoreCase(codigoNuevo)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Ya existe otro producto con ese código");
        }

        Categoria cat = categoriaRepository.findById(req.getCategoriaId())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));

        p.setCodigo(codigoNuevo);
        p.setNombre(req.getNombre().trim());
        p.setDescripcion(req.getDescripcion());
        p.setPrecio(req.getPrecio());
        p.setStock(req.getStock());
        p.setStockCritico(req.getStockCritico());
        p.setImagenUrl(req.getImagenUrl());
        p.setCategoria(cat);

        return toResponse(productoRepository.save(p));
    }

    public ProductoResponse ajustarStock(Long id, Integer cantidad) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        if (!Boolean.TRUE.equals(p.getActivo())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "El producto está inactivo y no admite movimientos de stock");
        }

        int nuevoStock = p.getStock() + cantidad;
        if (nuevoStock < 0) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Stock insuficiente para '" + p.getNombre() + "'. Disponible: " + p.getStock());
        }

        p.setStock(nuevoStock);
        return toResponse(productoRepository.save(p));
    }

    public void eliminar(Long id) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        p.setActivo(false);
        productoRepository.save(p);
    }

    public ProductoResponse toResponse(Producto p) {
        return ProductoResponse.builder()
                .id(p.getId())
                .codigo(p.getCodigo())
                .nombre(p.getNombre())
                .descripcion(p.getDescripcion())
                .precio(p.getPrecio())
                .stock(p.getStock())
                .stockCritico(p.getStockCritico())
                .stockCriticoAlerta(p.getStock() <= p.getStockCritico())
                .imagenUrl(p.getImagenUrl())
                .activo(p.getActivo())
                .categoria(categoriaService.toResponse(p.getCategoria()))
                .build();
    }
}