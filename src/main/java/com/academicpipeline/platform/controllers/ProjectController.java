package com.academicpipeline.platform.controllers;

import com.academicpipeline.platform.dto.AIResponseDto;
import com.academicpipeline.platform.dto.ProjectDto;
import com.academicpipeline.platform.entities.ProjectType;
import com.academicpipeline.platform.services.AIService;
import com.academicpipeline.platform.services.DocxExportService;
import com.academicpipeline.platform.services.ProjectService;
import com.academicpipeline.platform.services.PromptService;
import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final PromptService promptService;
    private final AIService aiService;
    private final DocxExportService docxExportService;

    @GetMapping("/projects/new")
    public String newProject(Model model) {
        ProjectDto projectDto = ProjectDto.builder()
                .type(ProjectType.ARTICLE)
                .title("Projeto sem título")
                .build();
        prepareForm(model, projectDto, true, null);
        return "projects/form";
    }

    @PostMapping("/projects")
    public String create(@ModelAttribute("project") ProjectDto projectDto, Principal principal) {
        ProjectDto saved = projectService.create(projectDto, principal.getName());
        return "redirect:/projects/" + saved.getId() + "/edit";
    }

    @GetMapping("/projects/{id}/edit")
    public String edit(@PathVariable Long id, Model model, Principal principal) {
        ProjectDto projectDto = projectService.findDtoByIdAndOwner(id, principal.getName());
        prepareForm(model, projectDto, false, null);
        return "projects/form";
    }

    @PostMapping("/projects/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("project") ProjectDto projectDto,
                         Principal principal) {
        projectService.update(id, projectDto, principal.getName());
        return "redirect:/projects/" + id + "/edit?saved";
    }

    @PostMapping("/projects/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal) {
        projectService.delete(id, principal.getName());
        return "redirect:/dashboard?deleted";
    }

    @PostMapping("/projects/{id}/autosave")
    @ResponseBody
    public Map<String, Object> autosave(@PathVariable Long id,
                                        @RequestBody ProjectDto projectDto,
                                        Principal principal) {
        ProjectDto saved = projectService.autosave(id, projectDto, principal.getName());
        Map<String, Object> response = new HashMap<>();
        response.put("status", "ok");
        response.put("projectId", saved.getId());
        return response;
    }

    @PostMapping("/projects/{id}/ai/suggest")
    public String suggest(@PathVariable Long id,
                          @RequestParam(defaultValue = "diagnostico") String promptKey,
                          Model model,
                          Principal principal) {
        ProjectDto projectDto = projectService.findDtoByIdAndOwner(id, principal.getName());
        String promptContent = promptService.loadPrompt(promptKey);
        AIResponseDto aiResponse = aiService.suggest(projectDto, promptContent);
        prepareForm(model, projectDto, false, aiResponse);
        return "projects/form";
    }

    @GetMapping("/projects/{id}/export-docx")
    public ResponseEntity<ByteArrayResource> exportDocx(@PathVariable Long id, Principal principal) {
        ProjectDto projectDto = projectService.findDtoByIdAndOwner(id, principal.getName());
        byte[] docx = docxExportService.export(projectDto);
        ByteArrayResource resource = new ByteArrayResource(docx);
        String filename = slug(projectDto.getTitle()) + ".docx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .contentLength(docx.length)
                .body(resource);
    }

    private void prepareForm(Model model, ProjectDto projectDto, boolean isNew, AIResponseDto aiResponse) {
        model.addAttribute("project", projectDto);
        model.addAttribute("projectTypes", ProjectType.values());
        model.addAttribute("isNew", isNew);
        model.addAttribute("aiResponse", aiResponse);
    }

    private String slug(String value) {
        String base = value == null || value.isBlank() ? "projeto" : value;
        return base.toLowerCase()
                .replaceAll("[^a-z0-9áàâãéêíóôõúç]+", "-")
                .replaceAll("-+", "-")
                .replaceAll("(^-|-$)", "");
    }
}
