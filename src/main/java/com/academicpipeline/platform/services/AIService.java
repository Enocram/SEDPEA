package com.academicpipeline.platform.services;

import com.academicpipeline.platform.dto.AIResponseDto;
import com.academicpipeline.platform.dto.ProjectDto;

public interface AIService {
    AIResponseDto suggest(ProjectDto projectDto, String promptContent);
}
