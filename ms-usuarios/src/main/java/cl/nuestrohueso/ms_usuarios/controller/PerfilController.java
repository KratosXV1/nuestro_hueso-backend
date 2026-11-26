package cl.nuestrohueso.ms_usuarios.controller;

import cl.nuestrohueso.ms_usuarios.dto.PerfilRequest;
import cl.nuestrohueso.ms_usuarios.dto.UsuarioResponse;
import cl.nuestrohueso.ms_usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/perfil")
@RequiredArgsConstructor
@Tag(name = "Perfil", description = "Gestión del perfil del usuario autenticado")
public class PerfilController {

    private final UsuarioService usuarioService;

    @Operation(summary = "Ver perfil propio (Con sesión)")
    @GetMapping
    public ResponseEntity<UsuarioResponse> verPerfil(Authentication authentication) {
        return ResponseEntity.ok(usuarioService.obtenerPorCorreo(authentication.getName()));
    }

    @Operation(summary = "Actualizar perfil propio (Con sesión)")
    @PutMapping
    public ResponseEntity<UsuarioResponse> actualizarPerfil(Authentication authentication,
                                                            @Valid @RequestBody PerfilRequest request) {
        return ResponseEntity.ok(usuarioService.actualizarPerfil(authentication.getName(), request));
    }
}