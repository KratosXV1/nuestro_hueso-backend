package cl.nuestrohueso.ms_ventas.controller;

import cl.nuestrohueso.ms_ventas.dto.BoletaResponse;
import cl.nuestrohueso.ms_ventas.dto.EstadoRequest;
import cl.nuestrohueso.ms_ventas.dto.VentaRequest;
import cl.nuestrohueso.ms_ventas.model.EstadoBoleta;
import cl.nuestrohueso.ms_ventas.security.UsuarioAutenticado;
import cl.nuestrohueso.ms_ventas.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ventas")
@RequiredArgsConstructor
@Tag(name = "Ventas y Boletas", description = "Registro de compras, historial de clientes y gestión de estados")
public class VentaController {

    private final VentaService ventaService;

    @Operation(summary = "Registrar una compra y descontar stock en ms-productos (Autenticado)")
    @PostMapping
    public ResponseEntity<BoletaResponse> crear(@Valid @RequestBody VentaRequest request,
                                                Authentication authentication) {
        UsuarioAutenticado usuario = (UsuarioAutenticado) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED).body(ventaService.registrarVenta(request, usuario));
    }

    @Operation(summary = "Listar historial de compras del usuario autenticado (Autenticado)")
    @GetMapping("/mis-compras")
    public ResponseEntity<List<BoletaResponse>> misCompras(Authentication authentication) {
        UsuarioAutenticado usuario = (UsuarioAutenticado) authentication.getPrincipal();
        return ResponseEntity.ok(ventaService.listarMisCompras(usuario));
    }

    @Operation(summary = "Listar todas las boletas con filtro opcional por estado (ADMIN / VENDEDOR)")
    @GetMapping
    public ResponseEntity<List<BoletaResponse>> listarTodas(
            @RequestParam(required = false) EstadoBoleta estado) {
        return ResponseEntity.ok(ventaService.listarTodas(estado));
    }

    @Operation(summary = "Obtener detalle de una boleta por ID (Dueño, ADMIN o VENDEDOR)")
    @GetMapping("/{id}")
    public ResponseEntity<BoletaResponse> obtenerPorId(@PathVariable Long id,
                                                       Authentication authentication) {
        UsuarioAutenticado usuario = (UsuarioAutenticado) authentication.getPrincipal();
        return ResponseEntity.ok(ventaService.obtenerPorId(id, usuario));
    }

    @Operation(summary = "Actualizar estado de boleta y restaurar stock si se anula (ADMIN / VENDEDOR)")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<BoletaResponse> cambiarEstado(@PathVariable Long id,
                                                        @Valid @RequestBody EstadoRequest request,
                                                        Authentication authentication) {
        UsuarioAutenticado usuario = (UsuarioAutenticado) authentication.getPrincipal();
        return ResponseEntity.ok(ventaService.cambiarEstado(id, request.getEstado(), usuario));
    }
}