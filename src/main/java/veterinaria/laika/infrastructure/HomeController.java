package veterinaria.laika.infrastructure;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "<h1>Bienvenido al API de Veterinaria Laika 🐾</h1><p>Desplegado correctamente en Railway.</p><p>Visita <a href='/swagger-ui.html'>Swagger UI</a> para ver la documentación.</p>";
    }
}