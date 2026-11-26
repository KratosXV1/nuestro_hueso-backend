package cl.nuestrohueso.ms_usuarios.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;

@Data
public class RegistroRequest {
    @Schema(example = "19876543-2")
    @NotBlank(message = "El RUN es obligatorio")
    private String run;

    @Schema(example = "Juan")
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @Schema(example = "Pérez")
    @NotBlank(message = "Los apellidos son obligatorios")
    private String apellidos;

    @Schema(example = "juan@correo.cl")
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Formato de correo inválido")
    private String correo;

    @Schema(example = "Cliente123!")
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    private String password;

    @Schema(example = "Metropolitana")
    private String region;

    @Schema(example = "Santiago")
    private String comuna;

    @Schema(example = "Av. Vicuña Mackenna 4917")
    private String direccion;

    @Schema(example = "2000-05-15")
    private LocalDate fechaNacimiento;
}
