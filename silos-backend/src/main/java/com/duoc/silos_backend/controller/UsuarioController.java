package com.duoc.silos_backend.controller;

import com.duoc.silos_backend.model.Usuario;
import com.duoc.silos_backend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private static final Set<String> ROLES_VALIDOS = Set.of("ADMIN", "ENCARGADO", "OPERADOR", "AUDITOR");

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public record LoginRequest(String correo, String password) {}
    public record RecuperarPasswordRequest(String correo, String nuevaPassword) {}
    public record ActualizarPerfilRequest(String nombre, String granjaAsignada, String password) {}

    @GetMapping
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtenerPorId(@PathVariable Long id) {
        return usuarioRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request.correo() == null || request.correo().isBlank()
                || request.password() == null || request.password().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Debe ingresar correo y contraseña."));
        }

        String correoLimpio = request.correo().trim().toLowerCase();
        Optional<Usuario> optUsuario = usuarioRepository.findByCorreo(correoLimpio);

        if (optUsuario.isEmpty()
                || !optUsuario.get().getPassword().equals(request.password())
                || Boolean.FALSE.equals(optUsuario.get().getActivo())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales inválidas o usuario inactivo."));
        }

        return ResponseEntity.ok(optUsuario.get());
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registrar(@RequestBody Usuario usuario) {
        if (usuario.getNombre() == null || usuario.getNombre().isBlank()
                || usuario.getCorreo() == null || usuario.getCorreo().isBlank()
                || usuario.getPassword() == null || usuario.getPassword().trim().length() < 6) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Nombre, correo y contraseña (mínimo 6 caracteres) son obligatorios."));
        }

        String correoLimpio = usuario.getCorreo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreo(correoLimpio)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "El correo ya está registrado."));
        }

        String rolNormalizado = (usuario.getRol() == null || usuario.getRol().isBlank())
                ? "OPERADOR"
                : usuario.getRol().trim().toUpperCase();

        if (!ROLES_VALIDOS.contains(rolNormalizado)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Rol inválido. Valores permitidos: ADMIN, ENCARGADO, OPERADOR, AUDITOR."));
        }

        usuario.setNombre(usuario.getNombre().trim());
        usuario.setCorreo(correoLimpio);
        usuario.setRol(rolNormalizado);
        usuario.setGranjaAsignada(usuario.getGranjaAsignada() == null ? "" : usuario.getGranjaAsignada().trim());
        if (usuario.getActivo() == null) {
            usuario.setActivo(true);
        }

        Usuario guardado = usuarioRepository.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/recuperar")
    public ResponseEntity<?> recuperarPassword(@RequestBody RecuperarPasswordRequest request) {
        if (request.correo() == null || request.correo().isBlank()
                || request.nuevaPassword() == null || request.nuevaPassword().trim().length() < 6) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Ingrese un correo válido y una nueva contraseña de al menos 6 caracteres."));
        }

        String correoLimpio = request.correo().trim().toLowerCase();
        Optional<Usuario> optUsuario = usuarioRepository.findByCorreo(correoLimpio);

        if (optUsuario.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No existe un usuario registrado con ese correo."));
        }

        Usuario usuario = optUsuario.get();
        usuario.setPassword(request.nuevaPassword());
        usuarioRepository.save(usuario);

        return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada correctamente."));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarPerfil(@PathVariable Long id, @RequestBody ActualizarPerfilRequest request) {
        Optional<Usuario> optUsuario = usuarioRepository.findById(id);
        if (optUsuario.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Usuario no encontrado."));
        }

        Usuario usuario = optUsuario.get();

        if (request.nombre() != null && !request.nombre().isBlank()) {
            usuario.setNombre(request.nombre().trim());
        }
        if (request.granjaAsignada() != null) {
            usuario.setGranjaAsignada(request.granjaAsignada().trim());
        }
        if (request.password() != null && !request.password().isBlank()) {
            if (request.password().trim().length() < 6) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "La nueva contraseña debe tener al menos 6 caracteres."));
            }
            usuario.setPassword(request.password());
        }

        Usuario actualizado = usuarioRepository.save(usuario);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        if (!usuarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        usuarioRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}