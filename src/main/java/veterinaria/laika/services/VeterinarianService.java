package veterinaria.laika.services;

import veterinaria.laika.domain.Veterinarian;
import veterinaria.laika.domain.VeterinarianRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class VeterinarianService {
    private static final Logger log = LoggerFactory.getLogger(VeterinarianService.class);
    private final VeterinarianRepository repository;

    public VeterinarianService(VeterinarianRepository repository) {
        this.repository = repository;
    }

    // LISTAR todos los veterinarios
    public List<Veterinarian> listar() {
        log.info("Laika Vet: Consultando staff médico");
        return repository.findAll();
    }

    // BUSCAR veterinario por ID
    public Optional<Veterinarian> buscarPorId(Long id) {
        log.info("Laika Vet: Buscando veterinario con ID: {}", id);
        return repository.findById(id);
    }

    // REGISTRAR nuevo veterinario
    public Veterinarian guardar(Veterinarian vet) {
        log.info("Laika Vet: Registrando veterinario: {}", vet.getFullName());
        return repository.save(vet);
    }

    // ACTUALIZAR datos del veterinario
    public Veterinarian actualizar(Long id, Veterinarian vet) {
        return repository.findById(id).map(existing -> {
            existing.setFullName(vet.getFullName());
            existing.setSpecialty(vet.getSpecialty());
            existing.setLicenseNumber(vet.getLicenseNumber());
            log.info("Laika Vet: Veterinario actualizado ID: {}", id);
            return repository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Veterinario no encontrado con ID: " + id));
    }

    // ELIMINAR veterinario
    public void eliminar(Long id) {
        log.warn("Laika Vet: Eliminando veterinario con ID: {}", id);
        repository.deleteById(id);
    }

    // VERIFICAR si existe un veterinario
    public boolean existePorId(Long id) {
        return repository.existsById(id);
    }
}