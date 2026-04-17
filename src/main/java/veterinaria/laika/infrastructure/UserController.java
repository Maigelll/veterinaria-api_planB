package veterinaria.laika.infrastructure;

import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import veterinaria.laika.domain.User;
import veterinaria.laika.services.UserService;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserService userService; // Ahora usa el SERVICE, no el Repository

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ========================
    // LISTAR TODOS LOS DUEÑOS
    // ========================
    @Operation(summary = "LISTAR DUEÑOS - Obtiene todos los usuarios registrados")
    @GetMapping
    public List<User> listar() {
        return userService.listar();
    }

    // ==========================
    // BUSCAR DUEÑO POR ID
    // ==========================
    @Operation(summary = "BUSCAR DUEÑO POR ID")
    @GetMapping("/{id}")
    public ResponseEntity<User> buscarPorId(@PathVariable Long id) {
        return userService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ============================
    // REGISTRAR NUEVO DUEÑO
    // ============================
    @Operation(summary = "REGISTRAR DUEÑO - Crea un nuevo usuario con email y contraseña")
    @PostMapping
    public User crear(@Valid @RequestBody User user) {
        return userService.guardar(user);
    }

    // ===========================================
    // ACTUALIZAR DATOS PERSONALES DEL DUEÑO
    // ===========================================
    @Operation(summary = "ACTUALIZAR DUEÑO - Modifica nombre, apellido y email")
    @PutMapping("/{id}")
    public ResponseEntity<User> actualizar(@PathVariable Long id, @Valid @RequestBody User user) {
        try {
            User actualizado = userService.actualizar(id, user);
            return ResponseEntity.ok(actualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ============================
    // LOGIN (INICIO DE SESIÓN)
    // ============================
    @Operation(summary = "LOGIN - Inicio de sesión con email y contraseña")
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");

        if (email == null || password == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Email y contraseña son obligatorios")
            );
        }

        Optional<User> user = userService.login(email, password);
        if (user.isPresent()) {
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Login exitoso",
                    "usuario", user.get()
            ));
        } else {
            return ResponseEntity.status(401).body(
                    Map.of("error", "Credenciales inválidas o usuario inactivo")
            );
        }
    }

    // ====================================
    // INACTIVAR USUARIO (no se borra)
    // ====================================
    @Operation(summary = "INACTIVAR DUEÑO - Desactiva un usuario sin borrarlo")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/inactivar")
    public ResponseEntity<User> inactivar(@PathVariable Long id) {
        try {
            User inactivado = userService.inactivar(id);
            return ResponseEntity.ok(inactivado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ====================================
    // ACTIVAR USUARIO (reactivar)
    // ====================================
    @Operation(summary = "ACTIVAR DUEÑO - Reactiva un usuario previamente inactivado")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/activar")
    public ResponseEntity<User> activar(@PathVariable Long id) {
        try {
            User activado = userService.activar(id);
            return ResponseEntity.ok(activado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ====================================
    // BORRAR DUEÑO (eliminación permanente)
    // ====================================
    @Operation(summary = "BORRAR DUEÑO - Elimina permanentemente un usuario")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (userService.buscarPorId(id).isPresent()) {
            userService.eliminar(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}