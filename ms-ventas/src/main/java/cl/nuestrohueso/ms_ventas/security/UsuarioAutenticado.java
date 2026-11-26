package cl.nuestrohueso.ms_ventas.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UsuarioAutenticado {
    private final Long id;
    private final String correo;
    private final String rol;
    private final String token;
}