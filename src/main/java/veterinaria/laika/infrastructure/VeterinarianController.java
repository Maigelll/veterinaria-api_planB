package veterinaria.laika.infrastructure;

import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import veterinaria.laika.domain.Veterinarian;
import veterinaria.laika.services.VeterinarianService;
import java.util.List;

@RestController
@RequestMapping("/api/veterinarians")
public class VeterinarianController {
    private static final Logger log = LoggerFactory.getLogger(VeterinarianController.class);
    private final VeterinarianService vetService; // Ahora usa el SERVICE, no el Repository

    public VeterinarianController(VeterinarianService vetService) {
        this.vetService = vetService;
    }

    // ==========================
    // LISTAR VETERINARIOS
    // ==========================
    @Operation(summary = "LISTAR VETERINARIOS")
    @GetMapping
    public List<Veterinarian> listar() {
        return vetService.listar();
    }

    // ================================
    // BUSCAR VETERINARIO POR ID
    // ================================
    @Operation(summary = "BUSCAR VETERINARIO POR ID")
    @GetMapping("/{id}")
    public ResponseEntity<Veterinarian> buscarPorId(@PathVariable Long id) {
        return vetService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ================================
    // REGISTRAR VETERINARIO
    // ================================
    @Operation(summary = "REGISTRAR VETERINARIO")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Veterinarian crear(@Valid @RequestBody Veterinarian vet) {
        return vetService.guardar(vet);
    }

    // ====================================
    // EDITAR VETERINARIO
    // ====================================
    @Operation(summary = "EDITAR VETERINARIO")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Veterinarian> actualizar(@PathVariable Long id, @Valid @RequestBody Veterinarian detalles) {
        try {
            Veterinarian actualizado = vetService.actualizar(id, detalles);
            return ResponseEntity.ok(actualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // BORRAR VETERINARIO

    @Operation(summary = "BORRAR VETERINARIO")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (vetService.existePorId(id)) {
            vetService.eliminar(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}