package cl.nuestrohueso.ms_productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductoRequest {
    @Schema(example = "PROD-001")
    @NotBlank(message = "El código es obligatorio")
    private String codigo;

    @Schema(example = "PlayStation 5 Slim")
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @Schema(example = "Consola PS5 edición estándar con lector de discos y 1TB SSD")
    private String descripcion;

    @Schema(example = "549990")
    @NotNull(message = "El precio es obligatorio")
    @Min(value = 1, message = "El precio debe ser mayor a 0")
    private Integer precio;

    @Schema(example = "15")
    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    @Schema(example = "3")
    @NotNull(message = "El stock crítico es obligatorio")
    @Min(value = 0, message = "El stock crítico no puede ser negativo")
    private Integer stockCritico;

    @Schema(example = "https://ejemplo.cl/ps5.jpg")
    private String imagenUrl;

    @Schema(example = "1")
    @NotNull(message = "La categoría es obligatoria")
    private Long categoriaId;
}