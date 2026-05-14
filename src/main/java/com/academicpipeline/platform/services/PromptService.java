package com.academicpipeline.platform.services;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromptService {

    private final ResourceLoader resourceLoader;

    public String loadPrompt(String key) {
        String safeKey = sanitizeKey(key);
        Resource resource = resourceLoader.getResource("classpath:prompts/" + safeKey + ".txt");
        try {
            if (!resource.exists()) {
                log.warn("Prompt não encontrado: {}", safeKey);
                return "Prompt padrão MOCK: revise clareza, coerência e estrutura acadêmica.";
            }
            return StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            log.error("Erro ao carregar prompt: {}", safeKey, exception);
            return "Prompt padrão MOCK: revise clareza, coerência e estrutura acadêmica.";
        }
    }

    private String sanitizeKey(String key) {
        if (key == null || key.isBlank()) {
            return "diagnostico";
        }
        return key.replaceAll("[^a-zA-Z0-9_-]", "").toLowerCase();
    }
}
