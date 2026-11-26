package cl.nuestrohueso.ms_usuarios.dto;

import cl.nuestrohueso.ms_usuarios.model.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class UsuarioRequest {
    @Schema(example = "18234567-9")
    @NotBlank(message = "El RUN es obligatorio")
    private String run;

    @Schema(example = "María")
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @Schema(example = "González")
    @NotBlank(message = "Los apellidos son obligatorios")
    private String apellidos;

    @Schema(example = "maria@levelup.cl")
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Formato de correo inválido")
    private String correo;

    @Schema(example = "Clave123!")
    private String password; // Opcional al editar

    @Schema(example = "VENDEDOR")
    @NotNull(message = "El rol es obligatorio")
    private Rol rol;

    private String region;
    private String comuna;
    private String direccion;
    private LocalDate fechaNacimiento;
}