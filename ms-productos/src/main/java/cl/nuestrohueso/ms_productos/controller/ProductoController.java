package cl.nuestrohueso.ms_productos.controller;

import cl.nuestrohueso.ms_productos.dto.ProductoRequest;
import cl.nuestrohueso.ms_productos.dto.ProductoResponse;
import cl.nuestrohueso.ms_productos.dto.StockRequest;
import cl.nuestrohueso.ms_productos.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Catálogo, filtros, stock crítico y administración de productos")
public class ProductoController {

    private final ProductoService productoService;

    @Operation(summary = "Listar productos con filtro opcional por categoría, texto y activos (Público)")
    @GetMapping
    public ResponseEntity<List<ProductoResponse>> listar(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "false") boolean incluirInactivos) {
        return ResponseEntity.ok(productoService.listar(categoriaId, q, incluirInactivos));
    }

    @Operation(summary = "Listar productos activos con stock menor o igual al stock crítico (Público)")
    @GetMapping("/criticos")
    public ResponseEntity<List<ProductoResponse>> listarCriticos() {
        return ResponseEntity.ok(productoService.listarCriticos());
    }

    @Operation(summary = "Obtener producto por ID (Público)")
    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    @Operation(summary = "Crear producto (ADMIN)")
    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    @Operation(summary = "Actualizar producto (ADMIN)")
    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponse> actualizar(@PathVariable Long id,
                                                       @Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.ok(productoService.actualizar(id, request));
    }

    @Operation(summary = "Ajustar stock sumando o restando unidades (Autenticado)")
    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductoResponse> ajustarStock(@PathVariable Long id,
                                                         @Valid @RequestBody StockRequest request) {
        return ResponseEntity.ok(productoService.ajustarStock(id, request.getCantidad()));
    }

    @Operation(summary = "Desactivar producto / baja lógica (ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}