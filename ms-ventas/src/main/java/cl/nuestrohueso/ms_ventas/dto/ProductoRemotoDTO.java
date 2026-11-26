package cl.nuestrohueso.ms_ventas.dto;

import lombok.Data;

@Data
public class ProductoRemotoDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private Integer precio;
    private Integer stock;
    private Boolean activo;
}