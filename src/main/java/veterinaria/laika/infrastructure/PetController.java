package veterinaria.laika.infrastructure;

import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import veterinaria.laika.domain.Pet;
import veterinaria.laika.services.PetService;
import java.util.List;

@RestController
@RequestMapping("/api/pets")
public class PetController {
    private static final Logger log = LoggerFactory.getLogger(PetController.class);
    private final PetService petService; // Ahora usa el SERVICE, no el Repository

    public PetController(PetService petService) {
        this.petService = petService;
    }

    // ========================
    // LISTAR TODAS LAS MASCOTAS
    // ========================
    @Operation(summary = "LISTAR TODAS LAS MASCOTAS")
    @GetMapping
    public List<Pet> listar() {
        return petService.listar();
    }

    // ==========================
    // BUSCAR MASCOTA POR ID
    // ==========================
    @Operation(summary = "BUSCAR MASCOTA POR ID")
    @GetMapping("/{id}")
    public ResponseEntity<Pet> buscarPorId(@PathVariable Long id) {
        return petService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ================================
    // REGISTRAR MASCOTA - SOLO ADMIN
    // ================================
    @Operation(summary = "REGISTRAR MASCOTA - SOLO ADMIN")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Pet crear(@Valid @RequestBody Pet pet) {
        log.info("Laika Vet: Registrando nueva mascota: {}", pet.getName());
        return petService.guardar(pet);
    }

    // ====================================
    // EDITAR/ACTUALIZAR MASCOTA
    // ====================================
    @Operation(summary = "EDITAR/ACTUALIZAR MASCOTA")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Pet> actualizar(@PathVariable Long id, @Valid @RequestBody Pet petDetalles) {
        try {
            Pet actualizada = petService.actualizar(id, petDetalles);
            return ResponseEntity.ok(actualizada);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ============================
    // BORRAR MASCOTA
    // ============================
    @Operation(summary = "BORRAR MASCOTA")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (petService.existePorId(id)) {
            petService.eliminar(id);
            log.info("Laika Vet: Mascota eliminada ID: {}", id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}