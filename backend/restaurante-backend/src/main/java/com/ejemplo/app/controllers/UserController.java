package com.ejemplo.app.controllers;

import com.ejemplo.app.dto.LoginRequestDTO;
import com.ejemplo.app.dto.UserCreateRequestDTO;
import com.ejemplo.app.dto.UserDTO;
import com.ejemplo.app.dto.UserUpdateRequestDTO;
import com.ejemplo.app.models.Pedido;
import com.ejemplo.app.models.User;
import com.ejemplo.app.security.SesionTurno;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.CacheControl;
import com.ejemplo.app.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

@RestController
@AllArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Usuarios y autenticación", description = "Endpoints seguros de usuarios y login JWT")
public class UserController {

    private final UserService userService;
    private final SesionTurno sesiones;
    private final PasswordEncoder passwordEncoder;

    @PostMapping(value = {"/user", "/api/users/login"})
    @Operation(summary = "Autenticar usuario y devolver token JWT")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO request, HttpServletRequest http) {
        String username = request.getUsername().trim();
        User usuario = buscarUsuarioParaLogin(username);
        if (usuario == null || !passwordCoincide(request.getPassword(), usuario.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Usuario o contraseña incorrectos."));
        }

        List<String> roles = usuario.getRoles().stream()
                .filter(role -> role != null && !role.isBlank())
                .sorted()
                .toList();
        if (roles.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "El usuario no tiene un rol de acceso asignado."));
        }
        String id = "web".equals(http.getHeader("X-Costa-Norte-Sesion"))
                ? sesiones.iniciar(http, usuario.getId()) : null;
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(sesiones.emitir(usuario, id));
    }

    @PostMapping("/api/users")
    @Operation(summary = "Crear usuario y devolver su representación pública")
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody UserCreateRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(userService.createUser(toNewUser(request))));
    }

    @GetMapping("/api/users/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(userService.getUserById(id)));
    }

    @GetMapping("/api/users")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers().stream().map(this::toDto).toList());
    }

    @PutMapping("/api/users/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequestDTO request) {
        return ResponseEntity.ok(toDto(userService.updateUser(toUpdatedUser(id, request))));
    }

    @DeleteMapping("/api/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/users/buscar")
    public ResponseEntity<List<UserDTO>> buscarPorNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(userService.buscarPorNombre(nombre).stream().map(this::toDto).toList());
    }

    @GetMapping("/api/users/mayores")
    public ResponseEntity<List<UserDTO>> buscarUsuariosMayores(@RequestParam int edad) {
        return ResponseEntity.ok(userService.buscarUsuariosMayores(edad).stream().map(this::toDto).toList());
    }

    @GetMapping("/api/users/buscar-nombre-edad")
    public ResponseEntity<List<UserDTO>> buscarPorNombreYEdad(@RequestParam String nombre, @RequestParam int edad) {
        return ResponseEntity.ok(userService.buscarPorNombreYEdad(nombre, edad).stream().map(this::toDto).toList());
    }

    @GetMapping("/api/users/email")
    public ResponseEntity<UserDTO> buscarPorEmail(@RequestParam String email) {
        return ResponseEntity.ok(toDto(userService.buscarPorEmail(email)));
    }

    @GetMapping("/api/users/pedidos-join")
    public ResponseEntity<List<Pedido>> buscarPedidosPorNombreUsuario(@RequestParam String nombre) {
        return ResponseEntity.ok(userService.buscarPedidosPorNombreUsuario(nombre));
    }

    @GetMapping("/api/users/rango-edad")
    public ResponseEntity<List<UserDTO>> buscarPorRangoEdad(@RequestParam int minEdad, @RequestParam int maxEdad) {
        return ResponseEntity.ok(userService.buscarPorRangoEdad(minEdad, maxEdad).stream().map(this::toDto).toList());
    }

    private User buscarUsuarioParaLogin(String username) {
        try {
            return userService.buscarPorEmail(username);
        } catch (RuntimeException ignored) {
            return userService.getAllUsers().stream()
                    .filter(user -> (user.getEmail() != null && user.getEmail().equalsIgnoreCase(username))
                            || (user.getFirstName() != null && user.getFirstName().equalsIgnoreCase(username)))
                    .findFirst()
                    .orElse(null);
        }
    }

    private boolean passwordCoincide(String passwordIngresada, String passwordGuardada) {
        if (passwordGuardada == null) return false;
        if (passwordGuardada.startsWith("$2a$") || passwordGuardada.startsWith("$2b$")
                || passwordGuardada.startsWith("$2y$")) {
            return passwordEncoder.matches(passwordIngresada, passwordGuardada);
        }
        return passwordGuardada.equals(passwordIngresada);
    }

    private User toNewUser(UserCreateRequestDTO request) {
        return User.builder()
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(request.getPassword())
                .edad(request.getEdad())
                .roles(new HashSet<>())
                .build();
    }

    private User toUpdatedUser(Long id, UserUpdateRequestDTO request) {
        return User.builder()
                .id(id)
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(request.getPassword())
                .edad(request.getEdad())
                .build();
    }

    private UserDTO toDto(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .edad(user.getEdad())
                .roles(user.getRoles())
                .build();
    }
}
