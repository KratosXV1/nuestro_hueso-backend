package cl.nuestrohueso.ms_usuarios.dto;

import cl.nuestrohueso.ms_usuarios.model.Rol;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
public class UsuarioResponse {
    private Long id;
    private String run;
    private String nombre;
    private String apellidos;
    private String correo;
    private Rol rol;
    private String region;
    private String comuna;
    private String direccion;
    private LocalDate fechaNacimiento;
}