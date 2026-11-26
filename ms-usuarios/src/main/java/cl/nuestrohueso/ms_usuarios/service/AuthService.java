package cl.nuestrohueso.ms_usuarios.service;

import cl.nuestrohueso.ms_usuarios.dto.AuthResponse;
import cl.nuestrohueso.ms_usuarios.dto.LoginRequest;
import cl.nuestrohueso.ms_usuarios.dto.RefreshRequest;
import cl.nuestrohueso.ms_usuarios.dto.RegistroRequest;
import cl.nuestrohueso.ms_usuarios.exception.BusinessException;
import cl.nuestrohueso.ms_usuarios.model.Rol;
import cl.nuestrohueso.ms_usuarios.model.Usuario;
import cl.nuestrohueso.ms_usuarios.repository.UsuarioRepository;
import cl.nuestrohueso.ms_usuarios.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    public AuthResponse login(LoginRequest req) {
        Usuario usuario = usuarioRepository.findByCorreo(req.getCorreo())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));

        if (!passwordEncoder.matches(req.getPassword(), usuario.getPassword())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }

        return AuthResponse.builder()
                .accessToken(jwtService.generateAccessToken(usuario))
                .refreshToken(jwtService.generateRefreshToken(usuario))
                .usuario(usuarioService.toResponse(usuario))
                .build();
    }

    public AuthResponse registro(RegistroRequest req) {
        if (!RunValidator.isValid(req.getRun())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "El RUN ingresado no es válido");
        }
        if (usuarioRepository.existsByRun(req.getRun())) {
            throw new BusinessException(HttpStatus.CONFLICT, "El RUN ya se encuentra registrado");
        }
        if (usuarioRepository.existsByCorreo(req.getCorreo())) {
            throw new BusinessException(HttpStatus.CONFLICT, "El correo ya se encuentra registrado");
        }

        Usuario nuevo = Usuario.builder()
                .run(req.getRun())
                .nombre(req.getNombre())
                .apellidos(req.getApellidos())
                .correo(req.getCorreo())
                .password(passwordEncoder.encode(req.getPassword()))
                .rol(Rol.CLIENTE)
                .region(req.getRegion())
                .comuna(req.getComuna())
                .direccion(req.getDireccion())
                .fechaNacimiento(req.getFechaNacimiento())
                .build();

        Usuario guardado = usuarioRepository.save(nuevo);

        return AuthResponse.builder()
                .accessToken(jwtService.generateAccessToken(guardado))
                .refreshToken(jwtService.generateRefreshToken(guardado))
                .usuario(usuarioService.toResponse(guardado))
                .build();
    }

    public AuthResponse refresh(RefreshRequest req) {
        String token = req.getRefreshToken();
        if (!jwtService.isTokenValid(token) || !"REFRESH".equals(jwtService.extractTipo(token))) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Refresh token inválido o expirado");
        }

        String correo = jwtService.extractCorreo(token);
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        return AuthResponse.builder()
                .accessToken(jwtService.generateAccessToken(usuario))
                .refreshToken(jwtService.generateRefreshToken(usuario))
                .usuario(usuarioService.toResponse(usuario))
                .build();
    }
}