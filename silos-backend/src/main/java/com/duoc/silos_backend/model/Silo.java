package com.duoc.silos_backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;
@Entity
@Data
public class Silo {

    @Id
    private String idSilo; // Ej: &quot;SILO-10&quot; (lo define la app)
    private String granjaNombre;
    private String tipoAlimento;
    private Double capacidadTotalKg;
    private Double nivelActualKg;
    private Double consumoDiarioKg;
    private Long fechaActualizacion; // milisegundos
    private String fotoUri;
}