package com.avance1DWI.clinica_backend.config;

import com.avance1DWI.clinica_backend.entity.Usuario;
import com.avance1DWI.clinica_backend.enums.Rol;
import com.avance1DWI.clinica_backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;
    private final String patientPassword;

    public DataInitializer(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.admin-password:}") String adminPassword,
            @Value("${app.bootstrap.patient-password:}") String patientPassword) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
        this.patientPassword = patientPassword;
    }

    @Override
    public void run(String... args) {
        if (!adminPassword.isBlank() && usuarioRepository.findByCorreo("admin@clinica.com").isEmpty()) {
            Usuario admin = new Usuario(
                    "Jhon",
                    "Sallo",
                    "admin@clinica.com",
                    passwordEncoder.encode(adminPassword),
                    Rol.ADMINISTRADOR
            );
            usuarioRepository.save(admin);
            System.out.println(">> Usuario ADMINISTRADOR creado: admin@clinica.com");
        }

        if (!patientPassword.isBlank() && usuarioRepository.findByCorreo("mlopez@gmail.com").isEmpty()) {
            Usuario paciente = new Usuario(
                    "Miguel",
                    "Lopez",
                    "mlopez@gmail.com",
                    passwordEncoder.encode(patientPassword),
                    Rol.PACIENTE
            );
            usuarioRepository.save(paciente);
            System.out.println(">> Usuario PACIENTE creado: mlopez@gmail.com");
        }
    }
}