package com.academicpipeline.platform.services;

import com.academicpipeline.platform.dto.RegistrationDto;
import com.academicpipeline.platform.entities.AppUser;
import com.academicpipeline.platform.repositories.AppUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AppUser register(RegistrationDto dto) {
        String email = normalizeEmail(dto.getEmail());
        if (appUserRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Já existe uma conta cadastrada com este e-mail.");
        }

        AppUser user = AppUser.builder()
                .name(safeText(dto.getName(), "Usuário"))
                .email(email)
                .password(passwordEncoder.encode(dto.getPassword()))
                .role("USER")
                .build();

        AppUser saved = appUserRepository.save(user);
        log.info("Novo usuário cadastrado: {}", saved.getEmail());
        return saved;
    }

    public AppUser findByEmail(String email) {
        return appUserRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("E-mail é obrigatório.");
        }
        return email.trim().toLowerCase();
    }

    private String safeText(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
