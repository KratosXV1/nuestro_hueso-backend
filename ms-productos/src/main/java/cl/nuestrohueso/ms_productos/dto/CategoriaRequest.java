package cl.nuestrohueso.ms_productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategoriaRequest {
    @Schema(example = "Consolas")
    @NotBlank(message = "El nombre de la categoría es obligatorio")
    private String nombre;

    @Schema(example = "Consolas de videojuegos de última generación y retro")
    private String descripcion;
}