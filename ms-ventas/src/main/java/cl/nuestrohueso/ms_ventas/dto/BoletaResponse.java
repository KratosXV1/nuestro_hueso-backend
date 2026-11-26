package cl.nuestrohueso.ms_ventas.dto;

import cl.nuestrohueso.ms_ventas.model.EstadoBoleta;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class BoletaResponse {
    private Long id;
    private Long usuarioId;
    private String usuarioCorreo;
    private LocalDateTime fecha;
    private EstadoBoleta estado;
    private Integer total;
    private String direccionDespacho;
    private List<DetalleBoletaResponse> detalles;
}