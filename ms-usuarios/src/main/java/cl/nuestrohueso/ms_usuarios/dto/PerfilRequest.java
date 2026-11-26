package cl.nuestrohueso.ms_usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDate;

@Data
public class PerfilRequest {
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    private String apellidos;

    private String password;
    private String region;
    private String comuna;
    private String direccion;
    private LocalDate fechaNacimiento;
}