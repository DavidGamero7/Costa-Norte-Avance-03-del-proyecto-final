package com.ejemplo.app.controllers;

import com.ejemplo.app.dto.AuthResponseDTO;
import com.ejemplo.app.models.Pedido;
import com.ejemplo.app.models.User;
import com.ejemplo.app.security.JwtUtils;
import com.ejemplo.app.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@AllArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Usuarios & Autenticación", description = "Endpoints para CRUD de usuarios, filtros JPQL y login JWT")
public class UserController {

    private final UserService userService;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;

    // =========================================================================
    // 1. AUTENTICACIÓN / LOGIN JWT CON VALIDACIÓN REAL EN MYSQL
    // =========================================================================
    @PostMapping(value = {"/user", "/api/users/login"})
    @Operation(summary = "Autenticación de usuario con validación de contraseña y retorno de Token JWT")
    public ResponseEntity<?> login(
            @RequestParam(value = "user", required = false) String paramUser,
            @RequestParam(value = "password", required = false) String paramPwd,
            @RequestBody(required = false) Map<String, Object> body
    ) {
        String username = "";
        String password = "";

        if (body != null) {
            Object uObj = body.get("user") != null ? body.get("user")
                        : (body.get("username") != null ? body.get("username") : body.get("email"));
            Object pObj = body.get("password") != null ? body.get("password")
                        : (body.get("pwd") != null ? body.get("pwd") : body.get("pass"));

            if (uObj != null) username = uObj.toString().trim();
            if (pObj != null) password = pObj.toString();
        }

        if (username.isEmpty() && paramUser != null) username = paramUser.trim();
        if (password.isEmpty() && paramPwd != null) password = paramPwd;

        if (username.isEmpty() || password.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Debe ingresar usuario/correo y contraseña."));
        }

        // Buscar usuario en la base de datos por email o por nombre
        User usuarioBD = null;
        try {
            usuarioBD = userService.buscarPorEmail(username);
        } catch (Exception ignored) {
        }

        if (usuarioBD == null) {
            List<User> todos = userService.getAllUsers();
            for (User u : todos) {
                if ((u.getEmail() != null && u.getEmail().equalsIgnoreCase(username)) ||
                    (u.getFirstName() != null && u.getFirstName().equalsIgnoreCase(username))) {
                    usuarioBD = u;
                    break;
                }
            }
        }

        // Validar que el usuario exista en MySQL
        if (usuarioBD == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Usuario o correo no registrado."));
        }

        // Validar la contraseña (soporta BCrypt y texto plano)
        String claveGuardada = usuarioBD.getPassword();
        boolean claveValida = false;
        if (claveGuardada != null) {
            if (claveGuardada.startsWith("$2a$") || claveGuardada.startsWith("$2b$") || claveGuardada.startsWith("$2y$")) {
                claveValida = passwordEncoder.matches(password, claveGuardada);
            } else {
                claveValida = claveGuardada.equals(password);
            }
        }

        if (!claveValida) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Contraseña incorrecta."));
        }

        // Generar token JWT si la contraseña coincide
        List<String> roles = new ArrayList<>();
        roles.add("ROLE_USER");
        if ("admin".equalsIgnoreCase(username) || "ramesh".equalsIgnoreCase(username)
                || username.toLowerCase().contains("admin")) {
            roles.add("ROLE_ADMIN");
        }

        String token = jwtUtils.getJWTToken(username, roles);

        AuthResponseDTO response = new AuthResponseDTO();
        response.setUser(username);
        response.setToken(token);

        return ResponseEntity.ok(response);
    }

    // =========================================================================
    // 2. CRUD DE USUARIOS
    // =========================================================================

    @PostMapping("/api/users")
    @Operation(summary = "Crear nuevo usuario - Retorna 201 Created")
    public ResponseEntity<User> createUser(@Valid @RequestBody User user) {
        User savedUser = userService.createUser(user);
        return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
    }

    @GetMapping("/api/users/{id}")
    @Operation(summary = "Obtener usuario por ID - Retorna 200 OK")
    public ResponseEntity<User> getUserById(@PathVariable("id") Long userId) {
        User user = userService.getUserById(userId);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @GetMapping("/api/users")
    @Operation(summary = "Listar todos los usuarios - Retorna 200 OK")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @PutMapping("/api/users/{id}")
    @Operation(summary = "Actualizar usuario por ID - Retorna 200 OK")
    public ResponseEntity<User> updateUser(@PathVariable("id") Long userId, @Valid @RequestBody User user) {
        user.setId(userId);
        User updatedUser = userService.updateUser(user);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }

    @DeleteMapping("/api/users/{id}")
    @Operation(summary = "Eliminar usuario por ID - Retorna 200 OK")
    public ResponseEntity<String> deleteUser(@PathVariable("id") Long userId) {
        userService.deleteUser(userId);
        return new ResponseEntity<>("User successfully deleted!", HttpStatus.OK);
    }

    // =========================================================================
    // 3. CONSULTAS JPQL PERSONALIZADAS @Query
    // =========================================================================

    @GetMapping("/api/users/buscar")
    @Operation(summary = "JPQL con parámetro posicional ?1: SELECT u FROM User u WHERE u.firstName = ?1")
    public ResponseEntity<List<User>> buscarPorNombre(@RequestParam("nombre") String nombre) {
        List<User> users = userService.buscarPorNombre(nombre);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/api/users/mayores")
    @Operation(summary = "JPQL con parámetro con nombre :edad: SELECT u FROM User u WHERE u.edad > :edad")
    public ResponseEntity<List<User>> buscarUsuariosMayores(@RequestParam("edad") int edad) {
        List<User> users = userService.buscarUsuariosMayores(edad);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/api/users/buscar-nombre-edad")
    @Operation(summary = "JPQL combinado ?1 y ?2: SELECT u FROM User u WHERE u.firstName = ?1 AND u.edad = ?2")
    public ResponseEntity<List<User>> buscarPorNombreYEdad(
            @RequestParam("nombre") String nombre,
            @RequestParam("edad") int edad
    ) {
        List<User> users = userService.buscarPorNombreYEdad(nombre, edad);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/api/users/email")
    @Operation(summary = "JPQL con parámetro :email: SELECT u FROM User u WHERE u.email = :email")
    public ResponseEntity<User> buscarPorEmail(@RequestParam("email") String email) {
        User user = userService.buscarPorEmail(email);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/api/users/pedidos-join")
    @Operation(summary = "JPQL con JOIN: SELECT p FROM Pedido p JOIN p.usuario u WHERE u.firstName = :nombre")
    public ResponseEntity<List<Pedido>> buscarPedidosPorNombreUsuario(@RequestParam("nombre") String nombre) {
        List<Pedido> pedidos = userService.buscarPedidosPorNombreUsuario(nombre);
        return ResponseEntity.ok(pedidos);
    }

    @GetMapping("/api/users/rango-edad")
    @Operation(summary = "JPQL rango de edad: SELECT u FROM User u WHERE u.edad BETWEEN :minEdad AND :maxEdad")
    public ResponseEntity<List<User>> buscarPorRangoEdad(
            @RequestParam("minEdad") int minEdad,
            @RequestParam("maxEdad") int maxEdad
    ) {
        List<User> users = userService.buscarPorRangoEdad(minEdad, maxEdad);
        return ResponseEntity.ok(users);
    }
}