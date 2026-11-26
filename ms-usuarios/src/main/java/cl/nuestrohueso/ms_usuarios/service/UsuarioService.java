package cl.nuestrohueso.ms_usuarios.service;

import cl.nuestrohueso.ms_usuarios.dto.PerfilRequest;
import cl.nuestrohueso.ms_usuarios.dto.UsuarioRequest;
import cl.nuestrohueso.ms_usuarios.dto.UsuarioResponse;
import cl.nuestrohueso.ms_usuarios.exception.BusinessException;
import cl.nuestrohueso.ms_usuarios.model.Usuario;
import cl.nuestrohueso.ms_usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UsuarioResponse obtenerPorId(Long id) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return toResponse(u);
    }

    public UsuarioResponse obtenerPorCorreo(String correo) {
        Usuario u = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return toResponse(u);
    }

    public UsuarioResponse crear(UsuarioRequest req) {
        if (!RunValidator.isValid(req.getRun())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "El RUN ingresado no es válido");
        }
        if (usuarioRepository.existsByRun(req.getRun())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Ya existe un usuario con ese RUN");
        }
        if (usuarioRepository.existsByCorreo(req.getCorreo())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Ya existe un usuario con ese correo");
        }
        if (req.getPassword() == null || req.getPassword().length() < 6) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 6 caracteres");
        }

        Usuario nuevo = Usuario.builder()
                .run(req.getRun())
                .nombre(req.getNombre())
                .apellidos(req.getApellidos())
                .correo(req.getCorreo())
                .password(passwordEncoder.encode(req.getPassword()))
                .rol(req.getRol())
                .region(req.getRegion())
                .comuna(req.getComuna())
                .direccion(req.getDireccion())
                .fechaNacimiento(req.getFechaNacimiento())
                .build();

        return toResponse(usuarioRepository.save(nuevo));
    }

    public UsuarioResponse actualizar(Long id, UsuarioRequest req) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        if (!RunValidator.isValid(req.getRun())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "El RUN ingresado no es válido");
        }
        if (!u.getRun().equals(req.getRun()) && usuarioRepository.existsByRun(req.getRun())) {
            throw new BusinessException(HttpStatus.CONFLICT, "El RUN ya está en uso por otro usuario");
        }
        if (!u.getCorreo().equals(req.getCorreo()) && usuarioRepository.existsByCorreo(req.getCorreo())) {
            throw new BusinessException(HttpStatus.CONFLICT, "El correo ya está en uso por otro usuario");
        }

        u.setRun(req.getRun());
        u.setNombre(req.getNombre());
        u.setApellidos(req.getApellidos());
        u.setCorreo(req.getCorreo());
        u.setRol(req.getRol());
        u.setRegion(req.getRegion());
        u.setComuna(req.getComuna());
        u.setDireccion(req.getDireccion());
        u.setFechaNacimiento(req.getFechaNacimiento());

        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            u.setPassword(passwordEncoder.encode(req.getPassword()));
        }

        return toResponse(usuarioRepository.save(u));
    }

    public void eliminar(Long id, String correoAdminActual) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        if (u.getCorreo().equalsIgnoreCase(correoAdminActual)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Un administrador no puede eliminarse a sí mismo");
        }
        usuarioRepository.delete(u);
    }

    public UsuarioResponse actualizarPerfil(String correo, PerfilRequest req) {
        Usuario u = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        u.setNombre(req.getNombre());
        u.setApellidos(req.getApellidos());
        u.setRegion(req.getRegion());
        u.setComuna(req.getComuna());
        u.setDireccion(req.getDireccion());
        u.setFechaNacimiento(req.getFechaNacimiento());

        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            u.setPassword(passwordEncoder.encode(req.getPassword()));
        }

        return toResponse(usuarioRepository.save(u));
    }

    public UsuarioResponse toResponse(Usuario u) {
        return UsuarioResponse.builder()
                .id(u.getId())
                .run(u.getRun())
                .nombre(u.getNombre())
                .apellidos(u.getApellidos())
                .correo(u.getCorreo())
                .rol(u.getRol())
                .region(u.getRegion())
                .comuna(u.getComuna())
                .direccion(u.getDireccion())
                .fechaNacimiento(u.getFechaNacimiento())
                .build();
    }
}