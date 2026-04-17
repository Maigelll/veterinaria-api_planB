package veterinaria.laika.infrastructure;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        // 1. Servidor de Desarrollo (Local)
        Server localServer = new Server();
        localServer.setUrl("http://localhost:8081");
        localServer.setDescription("Servidor de Desarrollo Local");

        // 2. Servidor de Producción (Railway)
        Server productionServer = new Server();
        productionServer.setUrl("https://veterinaria-production-1398.up.railway.app");
        productionServer.setDescription("Servidor de Producción - Railway");

        // 3. Configuración de Seguridad (Basic Auth)
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("basic");
        SecurityRequirement securityRequirement = new SecurityRequirement().addList("basicAuth");

        return new OpenAPI()
                .servers(List.of(localServer, productionServer))
                .components(new Components().addSecuritySchemes("basicAuth", securityScheme))
                .addSecurityItem(securityRequirement)
                .info(new Info()
                        .title("Veterinaria Laika API")
                        .version("1.0")
                        .description("Documentación oficial de los servicios de Veterinaria Laika (Mascotas, Usuarios y Veterinarios)"));
    }
}