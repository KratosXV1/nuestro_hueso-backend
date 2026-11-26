package cl.nuestrohueso.ms_productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StockRequest {
    @Schema(example = "-2", description = "Cantidad a sumar (positivo) o restar (negativo) del stock actual")
    @NotNull(message = "La cantidad de ajuste es obligatoria")
    private Integer cantidad;
}