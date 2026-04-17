package veterinaria.laika.services;

import veterinaria.laika.domain.Pet;
import veterinaria.laika.domain.PetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class PetService {
    private static final Logger log = LoggerFactory.getLogger(PetService.class);
    private final PetRepository repository;

    public PetService(PetRepository repository) {
        this.repository = repository;
    }

    // LISTAR todas las mascotas
    public List<Pet> listar() {
        log.info("Laika Vet: Listando todas las mascotas");
        return repository.findAll();
    }

    // BUSCAR mascota por ID
    public Optional<Pet> buscarPorId(Long id) {
        log.info("Laika Vet: Buscando mascota con ID: {}", id);
        return repository.findById(id);
    }

    // REGISTRAR nueva mascota
    public Pet guardar(Pet pet) {
        log.info("Laika Vet: Registrando nueva mascota: {}", pet.getName());
        return repository.save(pet);
    }

    // ACTUALIZAR datos de la mascota
    public Pet actualizar(Long id, Pet pet) {
        return repository.findById(id).map(existing -> {
            existing.setName(pet.getName());
            existing.setSpecies(pet.getSpecies());
            existing.setBreed(pet.getBreed()); // Bug anterior corregido: faltaba actualizar la raza
            existing.setAge(pet.getAge());
            existing.setOwner(pet.getOwner());
            log.info("Laika Vet: Mascota actualizada ID: {}", id);
            return repository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Mascota no encontrada con ID: " + id));
    }

    // ELIMINAR mascota
    public void eliminar(Long id) {
        log.warn("Laika Vet: Eliminando mascota con ID: {}", id);
        repository.deleteById(id);
    }

    // VERIFICAR si existe una mascota
    public boolean existePorId(Long id) {
        return repository.existsById(id);
    }
}