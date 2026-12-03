package com.duoc.silos_backend.repository;

import com.duoc.silos_backend.model.Silo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiloRepository extends JpaRepository< Silo, String >{

}