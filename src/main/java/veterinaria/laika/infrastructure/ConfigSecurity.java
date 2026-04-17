package veterinaria.laika.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Permite usar @PreAuthorize en los controladores
public class ConfigSecurity {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Deshabilitado para facilitar pruebas en Postman/Swagger
                .authorizeHttpRequests(auth -> auth
                        // Permitir acceso a Swagger sin autenticación
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                        // Permitir acceso a la página de inicio sin autenticación
                        .requestMatchers("/").permitAll()
                        // Permitir el endpoint de login sin autenticación (para que los usuarios puedan iniciar sesión)
                        .requestMatchers("/api/users/login").permitAll()
                        // Permitir el registro de usuarios sin autenticación
                        .requestMatchers("/api/users").permitAll()
                        // El resto de las APIs requieren autenticación
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults()) // Login básico HTTP (usuario/contraseña)
                .formLogin(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // Usuario ADMIN — puede crear, editar y borrar en todas las entidades
        UserDetails admin = User.withDefaultPasswordEncoder()
                .username("admin")
                .password("admin33")
                .roles("ADMIN")
                .build();

        // Usuario USER — solo puede consultar (listar y buscar)
        UserDetails user = User.withDefaultPasswordEncoder()
                .username("user")
                .password("User33")
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }
}