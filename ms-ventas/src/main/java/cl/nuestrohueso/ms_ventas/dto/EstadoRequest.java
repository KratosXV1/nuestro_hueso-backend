package cl.nuestrohueso.ms_ventas.dto;

import cl.nuestrohueso.ms_ventas.model.EstadoBoleta;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EstadoRequest {
    @Schema(example = "PAGADA")
    @NotNull(message = "El estado es obligatorio")
    private EstadoBoleta estado;
}