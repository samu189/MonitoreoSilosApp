package com.duoc.silos_backend.controller;

import com.duoc.silos_backend.model.Silo;
import com.duoc.silos_backend.repository.SiloRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/silos")
@CrossOrigin(origins = "*")
public class SiloController {
    private final SiloRepository repository;
    public SiloController(SiloRepository repository) {
        this.repository = repository;
    }

    // LEER TODOS (GET)
    @GetMapping
    public List<Silo> listar() {
        return repository.findAll();
    }

    // LEER UNO CON ID (GET)
    @GetMapping("/{id}")
    public ResponseEntity<Silo> obtener(@PathVariable String id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // CREAR (POST) - si el idSilo ya existe, lo remplaza
    @PostMapping
    public ResponseEntity<Silo> crear(@RequestBody Silo silo) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(repository.save(silo));
    }

    // ACTUALIZAR (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<Silo> actualizar(@PathVariable String id, @RequestBody Silo datos) {
        return repository.findById(id).map(silo -> {
            silo.setGranjaNombre(datos.getGranjaNombre());
            silo.setTipoAlimento(datos.getTipoAlimento());
            silo.setCapacidadTotalKg(datos.getCapacidadTotalKg());
            silo.setNivelActualKg(datos.getNivelActualKg());
            silo.setConsumoDiarioKg(datos.getConsumoDiarioKg());
            silo.setFechaActualizacion(datos.getFechaActualizacion());
            silo.setFotoUri(datos.getFotoUri());
            return ResponseEntity.ok(repository.save(silo));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ELIMINAR (DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        if ( repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
