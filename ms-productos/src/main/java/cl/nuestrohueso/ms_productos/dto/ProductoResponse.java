package cl.nuestrohueso.ms_productos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class ProductoResponse {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer precio;
    private Integer stock;
    private Integer stockCritico;
    private boolean stockCriticoAlerta;
    private String imagenUrl;
    private Boolean activo;
    private CategoriaResponse categoria;
}