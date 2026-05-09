package com.wizeline.core.components;

import com.wizeline.core.enums.Role;
import com.wizeline.core.entity.UserEntity;
import com.wizeline.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Componente que se ejecuta al iniciar la aplicación para asegurar
 * la existencia de un usuario maestro (administrador).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MasterUserInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        final String masterEmail = "master@wizeline.com";

        // Verificar si el usuario maestro ya existe en la base de datos
        if (userRepository.findByEmail(masterEmail).isEmpty()) {
            log.info("Usuario maestro no encontrado. Creando uno nuevo...");

            UserEntity masterUser = new UserEntity();
            masterUser.setName("Master User");
            masterUser.setEmail(masterEmail);
            // IMPORTANTE: Usa una contraseña segura y cámbiala.
            // Para producción, es mejor cargarla desde una variable de entorno o un vault.
            masterUser.setPassword(passwordEncoder.encode("MasterPassword123!"));
            masterUser.setRole(Role.ADMIN); // Asignar el rol de administrador
            masterUser.setActive(true);
            masterUser.setCreatedAt(LocalDateTime.now());

            userRepository.save(masterUser);
            log.info("Usuario maestro creado exitosamente con email: {}", masterEmail);
        } else {
            log.info("El usuario maestro ya existe. No se requiere ninguna acción.");
        }
    }
}
