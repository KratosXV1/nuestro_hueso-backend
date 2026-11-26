package cl.nuestrohueso.ms_ventas.service;

import cl.nuestrohueso.ms_ventas.client.ProductosClient;
import cl.nuestrohueso.ms_ventas.dto.*;
import cl.nuestrohueso.ms_ventas.exception.BusinessException;
import cl.nuestrohueso.ms_ventas.model.Boleta;
import cl.nuestrohueso.ms_ventas.model.DetalleBoleta;
import cl.nuestrohueso.ms_ventas.model.EstadoBoleta;
import cl.nuestrohueso.ms_ventas.repository.BoletaRepository;
import cl.nuestrohueso.ms_ventas.security.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final BoletaRepository boletaRepository;
    private final ProductosClient productosClient;

    public BoletaResponse registrarVenta(VentaRequest request, UsuarioAutenticado usuario) {
        Map<Long, Integer> cantidadesPorProducto = new LinkedHashMap<>();
        for (ItemVentaRequest item : request.getItems()) {
            cantidadesPorProducto.merge(item.getProductoId(), item.getCantidad(), Integer::sum);
        }

        // 1. Consultar catálogo y validar disponibilidad y stock antes de descontar
        Map<Long, ProductoRemotoDTO> productosValidados = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> entry : cantidadesPorProducto.entrySet()) {
            Long productoId = entry.getKey();
            int cantidadSolicitada = entry.getValue();

            ProductoRemotoDTO prod = productosClient.obtenerProducto(productoId);
            if (!Boolean.TRUE.equals(prod.getActivo())) {
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "El producto '" + prod.getNombre() + "' se encuentra inactivo");
            }
            if (prod.getStock() < cantidadSolicitada) {
                throw new BusinessException(HttpStatus.CONFLICT,
                        "Stock insuficiente para '" + prod.getNombre() + "'. Disponible: " + prod.getStock());
            }
            productosValidados.put(productoId, prod);
        }

        // 2. Descontar stock en ms-productos con compensación en caso de fallo intermedio
        Map<Long, Integer> descontados = new LinkedHashMap<>();
        try {
            for (Map.Entry<Long, Integer> entry : cantidadesPorProducto.entrySet()) {
                productosClient.ajustarStock(entry.getKey(), -entry.getValue(), usuario.getToken());
                descontados.put(entry.getKey(), entry.getValue());
            }
        } catch (RuntimeException ex) {
            for (Map.Entry<Long, Integer> revertir : descontados.entrySet()) {
                try {
                    productosClient.ajustarStock(revertir.getKey(), revertir.getValue(), usuario.getToken());
                } catch (Exception ignored) {
                }
            }
            throw ex;
        }

        // 3. Construir y persistir la boleta con sus detalles
        Boleta boleta = Boleta.builder()
                .usuarioId(usuario.getId())
                .usuarioCorreo(usuario.getCorreo())
                .fecha(LocalDateTime.now())
                .estado(EstadoBoleta.EMITIDA)
                .direccionDespacho(request.getDireccionDespacho().trim())
                .total(0)
                .build();

        int total = 0;
        for (Map.Entry<Long, Integer> entry : cantidadesPorProducto.entrySet()) {
            ProductoRemotoDTO prod = productosValidados.get(entry.getKey());
            int cantidad = entry.getValue();
            int subtotal = prod.getPrecio() * cantidad;
            total += subtotal;

            DetalleBoleta detalle = DetalleBoleta.builder()
                    .productoId(prod.getId())
                    .codigoProducto(prod.getCodigo())
                    .nombreProducto(prod.getNombre())
                    .precioUnitario(prod.getPrecio())
                    .cantidad(cantidad)
                    .subtotal(subtotal)
                    .build();

            boleta.agregarDetalle(detalle);
        }
        boleta.setTotal(total);

        return toResponse(boletaRepository.save(boleta));
    }

    public List<BoletaResponse> listarMisCompras(UsuarioAutenticado usuario) {
        return boletaRepository.findByUsuarioIdOrderByFechaDesc(usuario.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<BoletaResponse> listarTodas(EstadoBoleta estado) {
        List<Boleta> boletas = (estado != null)
                ? boletaRepository.findByEstadoOrderByFechaDesc(estado)
                : boletaRepository.findAllByOrderByFechaDesc();

        return boletas.stream().map(this::toResponse).toList();
    }

    public BoletaResponse obtenerPorId(Long id, UsuarioAutenticado usuario) {
        Boleta boleta = boletaRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Boleta no encontrada"));

        boolean esStaff = "ADMIN".equals(usuario.getRol()) || "VENDEDOR".equals(usuario.getRol());
        if (!esStaff && !boleta.getUsuarioId().equals(usuario.getId())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "No tiene permisos para ver esta boleta");
        }

        return toResponse(boleta);
    }

    public BoletaResponse cambiarEstado(Long id, EstadoBoleta nuevoEstado, UsuarioAutenticado usuario) {
        Boleta boleta = boletaRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Boleta no encontrada"));

        if (boleta.getEstado() == EstadoBoleta.ANULADA) {
            throw new BusinessException(HttpStatus.CONFLICT, "La boleta ya se encuentra anulada y no puede modificarse");
        }

        if (boleta.getEstado() == nuevoEstado) {
            return toResponse(boleta);
        }

        if (nuevoEstado == EstadoBoleta.ANULADA) {
            for (DetalleBoleta det : boleta.getDetalles()) {
                productosClient.ajustarStock(det.getProductoId(), det.getCantidad(), usuario.getToken());
            }
        }

        boleta.setEstado(nuevoEstado);
        return toResponse(boletaRepository.save(boleta));
    }

    public BoletaResponse toResponse(Boleta b) {
        List<DetalleBoletaResponse> detallesDto = b.getDetalles().stream()
                .map(d -> DetalleBoletaResponse.builder()
                        .id(d.getId())
                        .productoId(d.getProductoId())
                        .codigoProducto(d.getCodigoProducto())
                        .nombreProducto(d.getNombreProducto())
                        .precioUnitario(d.getPrecioUnitario())
                        .cantidad(d.getCantidad())
                        .subtotal(d.getSubtotal())
                        .build())
                .toList();

        return BoletaResponse.builder()
                .id(b.getId())
                .usuarioId(b.getUsuarioId())
                .usuarioCorreo(b.getUsuarioCorreo())
                .fecha(b.getFecha())
                .estado(b.getEstado())
                .total(b.getTotal())
                .direccionDespacho(b.getDireccionDespacho())
                .detalles(detallesDto)
                .build();
    }
}