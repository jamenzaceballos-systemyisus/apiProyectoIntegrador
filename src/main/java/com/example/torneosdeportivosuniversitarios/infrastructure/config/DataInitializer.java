package com.example.torneosdeportivosuniversitarios.infrastructure.config;

import com.example.torneosdeportivosuniversitarios.application.port.out.PasswordEncoderPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.RolRepositoryPort;
import com.example.torneosdeportivosuniversitarios.application.port.out.UsuarioRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.Rol;
import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoUsuario;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initDatabase(RolRepositoryPort rolRepository,
                                          UsuarioRepositoryPort usuarioRepository,
                                          PasswordEncoderPort passwordEncoder) {
        return args -> {
            // Inicializar Roles base si no existen
            Rol adminRol = rolRepository.findByNombre("ROLE_ADMIN").orElseGet(() ->
                    rolRepository.save(Rol.builder()
                            .nombre("ROLE_ADMIN")
                            .descripcion("Administrador del sistema")
                            .build())
            );

            rolRepository.findByNombre("ROLE_ARBITRO").orElseGet(() ->
                    rolRepository.save(Rol.builder()
                            .nombre("ROLE_ARBITRO")
                            .descripcion("Árbitro de partidos")
                            .build())
            );

            rolRepository.findByNombre("ROLE_ESTUDIANTE").orElseGet(() ->
                    rolRepository.save(Rol.builder()
                            .nombre("ROLE_ESTUDIANTE")
                            .descripcion("Estudiante/jugador")
                            .build())
            );

            // Crear o actualizar usuario ADMIN inicial por defecto
            Usuario admin = usuarioRepository.findByUsername("admin").orElse(null);
            if (admin == null) {
                admin = Usuario.builder()
                        .username("admin")
                        .email("admin@uniajc.edu.co")
                        .password(passwordEncoder.encode("admin123"))
                        .estado(EstadoUsuario.ACTIVO)
                        .rol(adminRol)
                        .fechaCreacion(LocalDateTime.now())
                        .build();
                usuarioRepository.save(admin);
            } else {
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRol(adminRol);
                admin.setEstado(EstadoUsuario.ACTIVO);
                usuarioRepository.save(admin);
            }
        };
    }
}
