package veterinaria.laika.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repositorio para la gestión de usuarios (dueños) en Laika Veterinaria.
 * Hereda de JpaRepository para proporcionar CRUD automático en MySQL.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Buscar usuario por email (usado para el login)
    Optional<User> findByEmail(String email);
}