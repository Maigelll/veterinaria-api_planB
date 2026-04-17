package veterinaria.laika.services;

import veterinaria.laika.domain.User;
import veterinaria.laika.domain.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    // LISTAR todos los usuarios
    public List<User> listar() {
        log.info("Laika Vet: Consultando lista de usuarios");
        return repository.findAll();
    }

    // BUSCAR usuario por ID
    public Optional<User> buscarPorId(Long id) {
        log.info("Laika Vet: Buscando usuario con ID: {}", id);
        return repository.findById(id);
    }

    // REGISTRAR nuevo usuario
    public User guardar(User user) {
        log.info("Laika Vet: Registrando nuevo usuario: {} {}", user.getNombre(), user.getApellido());
        return repository.save(user);
    }

    // ACTUALIZAR datos personales del usuario
    public User actualizar(Long id, User user) {
        return repository.findById(id).map(existing -> {
            existing.setNombre(user.getNombre());
            existing.setApellido(user.getApellido());
            existing.setEmail(user.getEmail());
            // No actualizamos password, rol ni estado activo aquí (por seguridad)
            log.info("Laika Vet: Usuario actualizado ID: {}", id);
            return repository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
    }

    // LOGIN — buscar por email y validar contraseña
    public Optional<User> login(String email, String password) {
        log.info("Laika Vet: Intento de login para email: {}", email);
        Optional<User> userOpt = repository.findByEmail(email);

        // Verificar que el usuario existe, la contraseña coincide y está activo
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getPassword().equals(password) && user.getActive()) {
                log.info("Laika Vet: Login exitoso para: {}", email);
                return Optional.of(user);
            }
            log.warn("Laika Vet: Login fallido para: {} (contraseña incorrecta o usuario inactivo)", email);
        } else {
            log.warn("Laika Vet: Login fallido - email no encontrado: {}", email);
        }
        return Optional.empty();
    }

    // INACTIVAR usuario (no se borra, solo se desactiva)
    public User inactivar(Long id) {
        return repository.findById(id).map(user -> {
            user.setActive(false);
            log.warn("Laika Vet: Usuario inactivado ID: {}", id);
            return repository.save(user);
        }).orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
    }

    // ACTIVAR usuario (reactivar uno previamente inactivado)
    public User activar(Long id) {
        return repository.findById(id).map(user -> {
            user.setActive(true);
            log.info("Laika Vet: Usuario reactivado ID: {}", id);
            return repository.save(user);
        }).orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
    }

    // ELIMINAR usuario permanentemente
    public void eliminar(Long id) {
        log.warn("Laika Vet: Eliminando usuario permanentemente ID: {}", id);
        repository.deleteById(id);
    }
}