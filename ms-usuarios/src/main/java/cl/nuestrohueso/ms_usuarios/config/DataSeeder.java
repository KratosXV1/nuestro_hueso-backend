package cl.nuestrohueso.ms_usuarios.config;

import cl.nuestrohueso.ms_usuarios.model.Rol;
import cl.nuestrohueso.ms_usuarios.model.Usuario;
import cl.nuestrohueso.ms_usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(Usuario.builder()
                    .run("11111111-1")
                    .nombre("Admin")
                    .apellidos("Principal")
                    .correo("admin@levelup.cl")
                    .password(passwordEncoder.encode("Admin123!"))
                    .rol(Rol.ADMIN)
                    .region("Metropolitana")
                    .comuna("Santiago")
                    .direccion("Av. Principal 100")
                    .build());

            usuarioRepository.save(Usuario.builder()
                    .run("22222222-2")
                    .nombre("Vendedor")
                    .apellidos("Tienda")
                    .correo("vendedor@levelup.cl")
                    .password(passwordEncoder.encode("Vendedor123!"))
                    .rol(Rol.VENDEDOR)
                    .region("Metropolitana")
                    .comuna("San Joaquín")
                    .direccion("Av. Vicuña Mackenna 4917")
                    .build());

            usuarioRepository.save(Usuario.builder()
                    .run("33333333-3")
                    .nombre("Cliente")
                    .apellidos("Prueba")
                    .correo("cliente@levelup.cl")
                    .password(passwordEncoder.encode("Cliente123!"))
                    .rol(Rol.CLIENTE)
                    .region("Metropolitana")
                    .comuna("La Granja")
                    .direccion("Calle Ejemplo 456")
                    .build());
        }
    }
}