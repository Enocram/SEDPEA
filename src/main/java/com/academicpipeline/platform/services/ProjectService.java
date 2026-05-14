package com.academicpipeline.platform.services;

import com.academicpipeline.platform.dto.ProjectDto;
import com.academicpipeline.platform.entities.AppUser;
import com.academicpipeline.platform.entities.Project;
import com.academicpipeline.platform.entities.ProjectType;
import com.academicpipeline.platform.repositories.ProjectRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public List<ProjectDto> listByOwner(String ownerEmail) {
        return projectRepository.findByOwnerEmailOrderByUpdatedAtDesc(ownerEmail)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectDto findDtoByIdAndOwner(Long id, String ownerEmail) {
        return toDto(findProject(id, ownerEmail));
    }

    @Transactional
    public ProjectDto create(ProjectDto dto, String ownerEmail) {
        AppUser owner = userService.findByEmail(ownerEmail);
        Project project = Project.builder()
                .title(safeText(dto.getTitle(), "Projeto sem título"))
                .theme(safeText(dto.getTheme(), ""))
                .type(dto.getType() == null ? ProjectType.ARTICLE : dto.getType())
                .mainText(safeText(dto.getMainText(), ""))
                .objectives(safeText(dto.getObjectives(), ""))
                .methodology(safeText(dto.getMethodology(), ""))
                .references(safeText(dto.getReferences(), ""))
                .owner(owner)
                .build();

        Project saved = projectRepository.save(project);
        log.info("Projeto criado: id={} owner={}", saved.getId(), ownerEmail);
        return toDto(saved);
    }

    @Transactional
    public ProjectDto update(Long id, ProjectDto dto, String ownerEmail) {
        Project project = findProject(id, ownerEmail);
        applyDto(project, dto);
        Project saved = projectRepository.save(project);
        log.info("Projeto atualizado: id={} owner={}", saved.getId(), ownerEmail);
        return toDto(saved);
    }

    @Transactional
    public ProjectDto autosave(Long id, ProjectDto dto, String ownerEmail) {
        Project project = findProject(id, ownerEmail);
        applyDto(project, dto);
        Project saved = projectRepository.save(project);
        log.info("Autosave concluído: id={} owner={}", saved.getId(), ownerEmail);
        return toDto(saved);
    }

    @Transactional
    public void delete(Long id, String ownerEmail) {
        Project project = findProject(id, ownerEmail);
        projectRepository.delete(project);
        log.info("Projeto removido: id={} owner={}", id, ownerEmail);
    }

    private Project findProject(Long id, String ownerEmail) {
        return projectRepository.findByIdAndOwnerEmail(id, ownerEmail)
                .orElseThrow(() -> new IllegalArgumentException("Projeto não encontrado ou sem permissão de acesso."));
    }

    private void applyDto(Project project, ProjectDto dto) {
        project.setTitle(safeText(dto.getTitle(), "Projeto sem título"));
        project.setTheme(safeText(dto.getTheme(), ""));
        project.setType(dto.getType() == null ? ProjectType.ARTICLE : dto.getType());
        project.setMainText(safeText(dto.getMainText(), ""));
        project.setObjectives(safeText(dto.getObjectives(), ""));
        project.setMethodology(safeText(dto.getMethodology(), ""));
        project.setReferences(safeText(dto.getReferences(), ""));
    }

    private ProjectDto toDto(Project project) {
        return ProjectDto.builder()
                .id(project.getId())
                .title(project.getTitle())
                .theme(project.getTheme())
                .type(project.getType())
                .mainText(project.getMainText())
                .objectives(project.getObjectives())
                .methodology(project.getMethodology())
                .references(project.getReferences())
                .build();
    }

    private String safeText(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
