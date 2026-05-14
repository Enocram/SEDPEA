package com.academicpipeline.platform.dto;

import com.academicpipeline.platform.entities.ProjectType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDto {
    private Long id;
    private String title;
    private String theme;
    private ProjectType type;
    private String mainText;
    private String objectives;
    private String methodology;
    private String references;
}
