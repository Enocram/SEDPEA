package com.academicpipeline.platform.services;

import com.academicpipeline.platform.dto.ProjectDto;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DocxExportService {

    public byte[] export(ProjectDto projectDto) {
        try (XWPFDocument document = new XWPFDocument(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            addTitle(document, safe(projectDto.getTitle(), "Projeto acadêmico"));
            addSection(document, "Texto principal", projectDto.getMainText());

            document.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            log.error("Erro ao exportar DOCX do projeto {}", projectDto.getId(), exception);
            throw new IllegalStateException("Não foi possível gerar o DOCX.", exception);
        }
    }

    private void addTitle(XWPFDocument document, String title) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun run = paragraph.createRun();
        run.setBold(true);
        run.setFontSize(18);
        run.setText(title);
    }

    private void addSection(XWPFDocument document, String heading, String body) {
        XWPFParagraph headingParagraph = document.createParagraph();
        XWPFRun headingRun = headingParagraph.createRun();
        headingRun.setBold(true);
        headingRun.setFontSize(13);
        headingRun.setText(heading);

        XWPFParagraph bodyParagraph = document.createParagraph();
        XWPFRun bodyRun = bodyParagraph.createRun();
        bodyRun.setFontSize(11);
        String[] lines = safe(body, "").split("\\R", -1);
        for (int index = 0; index < lines.length; index++) {
            bodyRun.setText(lines[index]);
            if (index < lines.length - 1) {
                bodyRun.addBreak();
            }
        }
    }

    private String safe(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
