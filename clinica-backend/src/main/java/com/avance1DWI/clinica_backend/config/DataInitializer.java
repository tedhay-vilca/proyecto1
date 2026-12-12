package com.avance1DWI.clinica_backend.config;

import com.avance1DWI.clinica_backend.entity.Usuario;
import com.avance1DWI.clinica_backend.enums.Rol;
import com.avance1DWI.clinica_backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final String LEGACY_ADMIN_EMAIL = "admin@clinica.com";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;
    private final String patientPassword;

    public DataInitializer(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.admin-email:admin@clinica.com}") String adminEmail,
            @Value("${app.bootstrap.admin-password:}") String adminPassword,
            @Value("${app.bootstrap.patient-password:}") String patientPassword) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.patientPassword = patientPassword;
    }

    @Override
    public void run(String... args) {
        if (!adminPassword.isBlank()) {
            var adminConfigurado = usuarioRepository.findByCorreo(adminEmail);
            var adminAnterior = adminEmail.equals(LEGACY_ADMIN_EMAIL)
                    ? Optional.<Usuario>empty()
                    : usuarioRepository.findByCorreo(LEGACY_ADMIN_EMAIL);

            if (adminConfigurado.isPresent() && adminAnterior.isPresent()) {
                throw new IllegalStateException(
                        "Hay dos cuentas de administrador; resuelve la cuenta anterior antes de cambiar el correo."
                );
            }

            Usuario admin = adminConfigurado.orElseGet(() -> adminAnterior.orElseGet(() ->
                    new Usuario(
                            "Jhon",
                            "Sallo",
                            adminEmail,
                            passwordEncoder.encode(adminPassword),
                            Rol.ADMINISTRADOR
                    )
            ));
            if (admin.getRol() != Rol.ADMINISTRADOR) {
                throw new IllegalStateException("El correo configurado ya pertenece a un usuario que no es administrador.");
            }

            admin.setCorreo(adminEmail);
            if (!passwordEncoder.matches(adminPassword, admin.getPassword())) {
                admin.setPassword(passwordEncoder.encode(adminPassword));
            }
            usuarioRepository.save(admin);
            System.out.println(">> Cuenta ADMINISTRADOR configurada: " + adminEmail);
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