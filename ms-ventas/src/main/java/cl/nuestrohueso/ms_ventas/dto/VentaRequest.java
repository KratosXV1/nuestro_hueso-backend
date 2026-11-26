package cl.nuestrohueso.ms_ventas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class VentaRequest {
    @Schema(example = "Av. Vicuña Mackenna 4917, San Joaquín")
    @NotBlank(message = "La dirección de despacho es obligatoria")
    private String direccionDespacho;

    @NotEmpty(message = "La venta debe incluir al menos un producto")
    @Valid
    private List<ItemVentaRequest> items;
}