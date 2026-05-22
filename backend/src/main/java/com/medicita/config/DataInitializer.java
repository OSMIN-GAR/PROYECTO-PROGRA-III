package com.medicita.config;

import com.medicita.entity.Specialty;
import com.medicita.entity.User;
import com.medicita.enums.UserRole;
import com.medicita.repository.SpecialtyRepository;
import com.medicita.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SpecialtyRepository specialtyRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.firstName:Super}")
    private String adminFirstName;

    @Value("${app.admin.lastName:Admin}")
    private String adminLastName;

    @Override
    @Transactional
    public void run(String... args) {
        seedAdmin();
        seedSpecialties();
    }

    private void seedAdmin() {
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = User.builder()
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .firstName(adminFirstName)
                    .lastName(adminLastName)
                    .role(UserRole.ADMIN)
                    .active(true)
                    .build();
            userRepository.save(admin);
            log.info("Admin user created: {}", adminEmail);
        }
    }

    private void seedSpecialties() {
        if (specialtyRepository.count() > 0) return;

        List<Specialty> specialties = List.of(
                Specialty.builder().name("Medicina General").description("Atención médica general").icon("local-hospital").color("#0A6EBD").build(),
                Specialty.builder().name("Cardiología").description("Enfermedades del corazón").icon("favorite").color("#DC2626").build(),
                Specialty.builder().name("Dermatología").description("Enfermedades de la piel").icon("spa").color("#D97706").build(),
                Specialty.builder().name("Pediatría").description("Atención médica para niños").icon("child-care").color("#059669").build(),
                Specialty.builder().name("Neurología").description("Enfermedades del sistema nervioso").icon("psychology").color("#7C3AED").build(),
                Specialty.builder().name("Ortopedia").description("Enfermedades del sistema musculoesquelético").icon("accessibility").color("#0891B2").build(),
                Specialty.builder().name("Ginecología").description("Salud reproductiva femenina").icon("pregnant-woman").color("#DB2777").build(),
                Specialty.builder().name("Oftalmología").description("Enfermedades de los ojos").icon("visibility").color("#2563EB").build(),
                Specialty.builder().name("Odontología").description("Salud dental y bucal").icon("sentiment-satisfied").color("#16A34A").build(),
                Specialty.builder().name("Psiquiatría").description("Salud mental").icon("self-improvement").color("#7C3AED").build()
        );

        specialtyRepository.saveAll(specialties);
        log.info("Seeded {} specialties", specialties.size());
    }
}
