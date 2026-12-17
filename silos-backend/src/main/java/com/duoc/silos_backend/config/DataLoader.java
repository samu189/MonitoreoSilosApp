package com.duoc.silos_backend.config;

import com.duoc.silos_backend.model.Usuario;
import com.duoc.silos_backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner cargarUsuariosIniciales(UsuarioRepository usuarioRepository) {
        return args -> {
            if (usuarioRepository.count() == 0) {
                usuarioRepository.save(new Usuario(
                        "Administrador Sistema",
                        "admin@silos.cl",
                        "admin123",
                        "ADMIN",
                        "Todas las granjas",
                        true
                ));
                usuarioRepository.save(new Usuario(
                        "Encargado de Granja",
                        "encargado@silos.cl",
                        "encargado123",
                        "ENCARGADO",
                        "Granja Norte",
                        true
                ));
                usuarioRepository.save(new Usuario(
                        "Operador de Planta",
                        "operador@silos.cl",
                        "operador123",
                        "OPERADOR",
                        "Granja Norte",
                        true
                ));
                usuarioRepository.save(new Usuario(
                        "Auditor de Consulta",
                        "auditor@silos.cl",
                        "auditor123",
                        "AUDITOR",
                        "Todas las granjas",
                        true
                ));
                System.out.println("DataLoader: 4 usuarios iniciales cargados correctamente.");
            }
        };
    }
}