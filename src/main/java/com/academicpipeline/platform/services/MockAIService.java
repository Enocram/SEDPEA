package com.academicpipeline.platform.services;

import com.academicpipeline.platform.dto.AIResponseDto;
import com.academicpipeline.platform.dto.ProjectDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MockAIService implements AIService {

    @Override
    public AIResponseDto suggest(ProjectDto projectDto, String promptContent) {
        String title = projectDto.getTitle() == null ? "Projeto acadêmico" : projectDto.getTitle();
        log.info("Gerando resposta MOCK para projeto: {}", title);

        String content = "Sugestão simulada para o projeto \"" + title + "\".\n\n"
                + "Tema identificado: " + safe(projectDto.getTheme()) + "\n\n"
                + "Com base no prompt carregado, este retorno MOCK sugere organizar o texto em: "
                + "contexto do problema, objetivo geral, objetivos específicos, metodologia e referências iniciais.\n\n"
                + "Prompt usado como base:\n"
                + abbreviate(promptContent, 700) + "\n\n"
                + "Observação: esta resposta é fictícia e serve apenas para validar o fluxo do MVP.";

        return AIResponseDto.builder()
                .title("Resposta IA MOCK")
                .content(content)
                .build();
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "não informado" : value;
    }

    private String abbreviate(String value, int limit) {
        if (value == null || value.isBlank()) {
            return "Prompt não encontrado.";
        }
        return value.length() <= limit ? value : value.substring(0, limit) + "...";
    }
}
