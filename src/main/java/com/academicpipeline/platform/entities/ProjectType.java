package com.academicpipeline.platform.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ProjectType {
    ARTICLE("Artigo"),
    DISSERTATION("Dissertação"),
    THESIS("Tese");

    private final String displayName;
}
